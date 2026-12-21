package com.librediagnostic.portable.presentation.dashboard;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.librediagnostic.portable.core.bluetooth.BluetoothManager;
import com.librediagnostic.portable.core.bluetooth.DiagnosticState;
import com.librediagnostic.portable.core.bluetooth.EcuProtocolNegotiator;
import com.librediagnostic.portable.core.bluetooth.ExtendedCanManager;
import com.librediagnostic.portable.core.logging.SessionLogger;
import com.librediagnostic.portable.core.logging.TelemetryLogEntry;
import com.librediagnostic.portable.core.parser.BrandParameterPreset;
import com.librediagnostic.portable.core.parser.BrandSpecificCommand;
import com.librediagnostic.portable.core.parser.ClearDtcCommand;
import com.librediagnostic.portable.core.parser.CoolantTemperatureCommand;
import com.librediagnostic.portable.core.parser.DtcDecoder;
import com.librediagnostic.portable.core.parser.DtcInfo;
import com.librediagnostic.portable.core.parser.EngineRpmCommand;
import com.librediagnostic.portable.core.parser.EngineTemperatureCommand;
import com.librediagnostic.portable.core.parser.ObdCommand;
import com.librediagnostic.portable.core.parser.PendingDtcCommand;
import com.librediagnostic.portable.core.parser.ReadDtcCommand;
import com.librediagnostic.portable.core.parser.ResponseParser;
import com.librediagnostic.portable.core.parser.VehicleSpeedCommand;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class DashboardViewModel extends ViewModel {

    private final MutableLiveData<DiagnosticState> uiState = new MutableLiveData<>(DiagnosticState.DISCONNECTED);
    private final MutableLiveData<String> activeBrandLiveData = new MutableLiveData<>("SAE STANDARD");
    private final MutableLiveData<String> rpmTelemetry = new MutableLiveData<>("0");
    private final MutableLiveData<String> speedTelemetry = new MutableLiveData<>("0");
    private final MutableLiveData<String> coolantTelemetry = new MutableLiveData<>("0");
    private final MutableLiveData<String> oilTelemetry = new MutableLiveData<>("0");
    private final MutableLiveData<Map<String, String>> brandExtendedLiveMetrics = new MutableLiveData<>(new LinkedHashMap<>());
    private final MutableLiveData<List<DtcInfo>> detailedDtcs = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<String> dtcClearConfirmation = new MutableLiveData<>("");
    private final MutableLiveData<Integer> loggedFramesCount = new MutableLiveData<>(0);

    private final BluetoothManager bluetoothManager;
    private final ExtendedCanManager extendedCanManager;
    private final EcuProtocolNegotiator protocolNegotiator;
    private final ResponseParser responseParser;
    private final SessionLogger sessionLogger;

    private final ObdCommand rpmCommand;
    private final ObdCommand speedCommand;
    private final ObdCommand coolantCommand;
    private final ObdCommand oilCommand;
    private final ObdCommand dtcCommand;
    private final ObdCommand pendingDtcCommand;
    private final ClearDtcCommand clearDtcCommand;

    private ScheduledExecutorService scheduler;
    private final ExecutorService commandExecutor;

    private volatile String selectedVehicleBrand = "SAE STANDARD";
    private volatile List<BrandParameterPreset.ParameterDefinition> activeBrandPresets = Collections.emptyList();
    private volatile long pollingIntervalMs = 300L;
    private volatile boolean isBusyWithPriorityCommand = false;
    private String lastConnectedMac = "00:11:22:33:44:55";

    public DashboardViewModel() {
        this.bluetoothManager = new BluetoothManager();
        this.extendedCanManager = new ExtendedCanManager(bluetoothManager);
        this.protocolNegotiator = new EcuProtocolNegotiator(bluetoothManager);
        this.responseParser = new ResponseParser();
        this.sessionLogger = new SessionLogger();

        this.rpmCommand = new EngineRpmCommand();
        this.speedCommand = new VehicleSpeedCommand();
        this.coolantCommand = new CoolantTemperatureCommand();
        this.oilCommand = new EngineTemperatureCommand();
        this.dtcCommand = new ReadDtcCommand();
        this.pendingDtcCommand = new PendingDtcCommand();
        this.clearDtcCommand = new ClearDtcCommand();

        this.commandExecutor = Executors.newSingleThreadExecutor();
    }

    public LiveData<DiagnosticState> getUiState() { return uiState; }
    public LiveData<String> getActiveBrandLiveData() { return activeBrandLiveData; }
    public LiveData<String> getRpmTelemetry() { return rpmTelemetry; }
    public LiveData<String> getSpeedTelemetry() { return speedTelemetry; }
    public LiveData<String> getCoolantTelemetry() { return coolantTelemetry; }
    public LiveData<String> getOilTelemetry() { return oilTelemetry; }
    public LiveData<Map<String, String>> getBrandExtendedLiveMetrics() { return brandExtendedLiveMetrics; }
    public LiveData<List<DtcInfo>> getDetailedDtcs() { return detailedDtcs; }
    public LiveData<String> getDtcClearConfirmation() { return dtcClearConfirmation; }
    public LiveData<Integer> getLoggedFramesCount() { return loggedFramesCount; }
    public SessionLogger getSessionLogger() { return sessionLogger; }

    public void setVehicleBrand(String brand) {
        if (brand != null && !brand.trim().isEmpty()) {
            this.selectedVehicleBrand = brand.trim().toUpperCase(Locale.US);
            this.activeBrandLiveData.postValue(this.selectedVehicleBrand);
        }
    }

    public void setActiveBrandParameters(List<BrandParameterPreset.ParameterDefinition> presets) {
        if (presets == null) {
            this.activeBrandPresets = Collections.emptyList();
            this.brandExtendedLiveMetrics.postValue(new LinkedHashMap<>());
            return;
        }
        this.activeBrandPresets = Collections.unmodifiableList(new ArrayList<>(presets));
        Map<String, String> initialMap = new LinkedHashMap<>();
        for (BrandParameterPreset.ParameterDefinition def : this.activeBrandPresets) {
            initialMap.put(def.getDisplayName(), "0 " + def.getUnit());
        }
        this.brandExtendedLiveMetrics.postValue(initialMap);
    }

    public void setPollingIntervalMs(long intervalMs) {
        if (intervalMs >= 100L && intervalMs <= 5000L && this.pollingIntervalMs != intervalMs) {
            this.pollingIntervalMs = intervalMs;
            if (bluetoothManager.isConnected()) {
                stopTelemetryStreamLoop();
                startTelemetryStreamLoop();
            }
        }
    }

    public void setSessionLoggingEnabled(boolean enabled) {
        sessionLogger.setRecording(enabled);
    }

    public void resetLoggingSession() {
        sessionLogger.startNewSession();
        loggedFramesCount.postValue(0);
    }

    public void establishVehicleSession(String macAddress) {
        if (macAddress != null && !macAddress.trim().isEmpty()) {
            this.lastConnectedMac = macAddress.trim();
        }
        stopTelemetryStreamLoop();
        bluetoothManager.disconnect();
        uiState.setValue(DiagnosticState.CONNECTING);

        bluetoothManager.connect(this.lastConnectedMac, new BluetoothManager.ConnectionCallback() {
            @Override
            public void onSuccess() {
                uiState.postValue(DiagnosticState.INITIALIZING);
                commandExecutor.execute(() -> {
                    try {
                        protocolNegotiator.negotiateOptimalProtocol();
                        extendedCanManager.resetToDefaultObdBroadcast();
                    } catch (Exception ignored) {
                    }
                    uiState.postValue(DiagnosticState.CONNECTED_READY);
                    startTelemetryStreamLoop();
                });
            }

            @Override
            public void onFailure(Throwable throwable) {
                uiState.postValue(DiagnosticState.ERROR);
                resetTelemetryFields();
            }
        });
    }

    public void clearVehicleDtcs() {
        if (!bluetoothManager.isConnected()) {
            dtcClearConfirmation.postValue("Cannot clear DTCs: Adapter disconnected.");
            return;
        }

        isBusyWithPriorityCommand = true;
        commandExecutor.execute(() -> {
            try {
                extendedCanManager.resetToDefaultObdBroadcast();
                OutputStream out = bluetoothManager.getOutputStream();
                InputStream in = bluetoothManager.getInputStream();

                String rawResponse = executeTransaction(out, in, clearDtcCommand.getRawCommand());
                String status = responseParser.dispatchAndParse(clearDtcCommand.getRawCommand(), rawResponse);

                if (clearDtcCommand.isClearConfirmed(status)) {
                    detailedDtcs.postValue(new ArrayList<>());
                    dtcClearConfirmation.postValue("CONFIRMED: Active DTCs and MIL successfully cleared.");
                } else {
                    dtcClearConfirmation.postValue("FAILED: ECU rejected DTC clear request (" + status + ").");
                }
            } catch (Exception e) {
                dtcClearConfirmation.postValue("ERROR: Communication failed during DTC clear.");
            } finally {
                isBusyWithPriorityCommand = false;
            }
        });
    }

    private void startTelemetryStreamLoop() {
        uiState.postValue(DiagnosticState.STREAMING);
        scheduler = Executors.newSingleThreadScheduledExecutor();

        scheduler.scheduleAtFixedRate(() -> {
            if (isBusyWithPriorityCommand) {
                return;
            }
            if (!bluetoothManager.isConnected()) {
                handleSessionFailure();
                return;
            }
            try {
                OutputStream out = bluetoothManager.getOutputStream();
                InputStream in = bluetoothManager.getInputStream();
                String rpmRaw = executeTransaction(out, in, rpmCommand.getRawCommand());
                String parsedRpm = responseParser.dispatchAndParse(rpmCommand.getRawCommand(), rpmRaw);
                rpmTelemetry.postValue(parsedRpm);
                String speedRaw = executeTransaction(out, in, speedCommand.getRawCommand());
                String parsedSpeed = responseParser.dispatchAndParse(speedCommand.getRawCommand(), speedRaw);
                speedTelemetry.postValue(parsedSpeed);
                String coolantRaw = executeTransaction(out, in, coolantCommand.getRawCommand());
                String parsedCoolant = responseParser.dispatchAndParse(coolantCommand.getRawCommand(), coolantRaw);
                coolantTelemetry.postValue(parsedCoolant);
                String oilRaw = executeTransaction(out, in, oilCommand.getRawCommand());
                String parsedOil = responseParser.dispatchAndParse(oilCommand.getRawCommand(), oilRaw);
                oilTelemetry.postValue(parsedOil);
// Poll Brand-Specific Extended UDS Parameters (Milestone L)
                Map<String, String> currentExtendedValues = pollActiveBrandParameters();
                if (!currentExtendedValues.isEmpty()) {
                    brandExtendedLiveMetrics.postValue(currentExtendedValues);
                }
// Poll Confirmed (Mode 03) & Pending (Mode 07) DTCs
                List combinedDtcs = new ArrayList<>();
                String dtcRaw = executeTransaction(out, in, dtcCommand.getRawCommand());
                String cleanedDtcHex = responseParser.sanitize(dtcRaw);
                if (!responseParser.isErrorFrame(cleanedDtcHex) && cleanedDtcHex.contains("43")) {
                    int idx = cleanedDtcHex.indexOf("43");
                    combinedDtcs.addAll(DtcDecoder.decodeDtcPayloadWithDescriptions(cleanedDtcHex.substring(idx + 2), selectedVehicleBrand));
                }
                String pendingRaw = executeTransaction(out, in, pendingDtcCommand.getRawCommand());
                String cleanedPendingHex = responseParser.sanitize(pendingRaw);
                if (!responseParser.isErrorFrame(cleanedPendingHex) && cleanedPendingHex.contains("47")) {
                    int idx = cleanedPendingHex.indexOf("47");
                    for (DtcInfo pending : DtcDecoder.decodeDtcPayloadWithDescriptions(cleanedPendingHex.substring(idx + 2), selectedVehicleBrand)) {
                        if (!combinedDtcs.contains(pending)) {
                            combinedDtcs.add(pending);
                        }
                    }
                }
                detailedDtcs.postValue(combinedDtcs);
// Record Snapshot to SessionLogger (Milestone M)
                TelemetryLogEntry logEntry = new TelemetryLogEntry(
                        System.currentTimeMillis(),
                        selectedVehicleBrand,
                        parsedRpm,
                        parsedSpeed,
                        parsedCoolant,
                        parsedOil,
                        currentExtendedValues,
                        combinedDtcs
                );
                sessionLogger.recordEntry(logEntry);
                loggedFramesCount.postValue(sessionLogger.getEntryCount());
            } catch (Exception e) {
                handleSessionFailure();
            }
        }, 0, pollingIntervalMs, TimeUnit.MILLISECONDS);
    }
    private Map<String, String> pollActiveBrandParameters() {
        List<BrandParameterPreset.ParameterDefinition> presets = this.activeBrandPresets;
        if (presets == null || presets.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<String, String> results = new LinkedHashMap<>();
        try {
            for (BrandParameterPreset.ParameterDefinition def : presets) {
                BrandSpecificCommand cmd = def.toExecutableCommand();
                responseParser.registerDynamicCommand(cmd);
                boolean configured = def.is29Bit()
                        ? extendedCanManager.configureExtended29BitCan(def.getCanHeader(), null)
                        : extendedCanManager.configureStandard11BitCan(def.getCanHeader(), null);
                if (configured) {
                    String rawFrame = extendedCanManager.executeRawCanFrame(cmd.getRawCommand());
                    String sanitized = responseParser.sanitize(rawFrame);
                    String stripped = responseParser.stripCanHeader(sanitized, def.is29Bit());
                    String rawNumeric = responseParser.dispatchAndParse(cmd.getRawCommand(), stripped);
                    try {
                        double val = Double.parseDouble(rawNumeric);
                        double scaled = (val * def.getScaleFactor()) + def.getOffset();
                        results.put(def.getDisplayName(), String.format(Locale.US, "%.2f %s", scaled, def.getUnit()));
                    } catch (NumberFormatException nfe) {
                        results.put(def.getDisplayName(), rawNumeric + " " + def.getUnit());
                    }
                }
            }
            extendedCanManager.resetToDefaultObdBroadcast();
        } catch (Exception ignored) {
        }
        return results;
    }
    private synchronized String executeTransaction(OutputStream out, InputStream in, String cmd) throws Exception {
        out.write((cmd + "\r").getBytes(StandardCharsets.US_ASCII));
        out.flush();
        byte[] buffer = new byte[512];
        int bytesRead = in.read(buffer);
        if (bytesRead > 0) {
            return new String(buffer, 0, bytesRead, StandardCharsets.US_ASCII);
        }
        return "";
    }
    private void handleSessionFailure() {
        bluetoothManager.disconnect();
        uiState.postValue(DiagnosticState.ERROR);
        resetTelemetryFields();
        stopTelemetryStreamLoop();
    }
    private void resetTelemetryFields() {
        rpmTelemetry.postValue("0");
        speedTelemetry.postValue("0");
        coolantTelemetry.postValue("0");
        oilTelemetry.postValue("0");
        detailedDtcs.postValue(new ArrayList<>());
    }
    private void stopTelemetryStreamLoop() {
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdown();
        }
    }
    @Override
    protected void onCleared() {
        super.onCleared();
        stopTelemetryStreamLoop();
        commandExecutor.shutdown();
        bluetoothManager.disconnect();
    }
}