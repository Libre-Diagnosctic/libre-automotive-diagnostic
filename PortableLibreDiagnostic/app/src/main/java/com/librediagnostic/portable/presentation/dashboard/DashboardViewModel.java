package com.librediagnostic.portable.presentation.dashboard;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.librediagnostic.portable.core.bluetooth.BluetoothManager;
import com.librediagnostic.portable.core.bluetooth.DiagnosticState;
import com.librediagnostic.portable.core.bluetooth.ExtendedCanManager;
import com.librediagnostic.portable.core.parser.ClearDtcCommand;
import com.librediagnostic.portable.core.parser.CoolantTemperatureCommand;
import com.librediagnostic.portable.core.parser.DtcDecoder;
import com.librediagnostic.portable.core.parser.DtcInfo;
import com.librediagnostic.portable.core.parser.EngineRpmCommand;
import com.librediagnostic.portable.core.parser.EngineTemperatureCommand;
import com.librediagnostic.portable.core.parser.ObdCommand;
import com.librediagnostic.portable.core.parser.ReadDtcCommand;
import com.librediagnostic.portable.core.parser.ResponseParser;
import com.librediagnostic.portable.core.parser.VehicleSpeedCommand;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class DashboardViewModel extends ViewModel {

    private final MutableLiveData<DiagnosticState> uiState = new MutableLiveData<>(DiagnosticState.DISCONNECTED);
    private final MutableLiveData<String> rpmTelemetry = new MutableLiveData<>("0");
    private final MutableLiveData<String> speedTelemetry = new MutableLiveData<>("0");
    private final MutableLiveData<String> coolantTelemetry = new MutableLiveData<>("0");
    private final MutableLiveData<String> oilTelemetry = new MutableLiveData<>("0");
    private final MutableLiveData<List<DtcInfo>> detailedDtcs = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<String> dtcClearConfirmation = new MutableLiveData<>("");
    private final MutableLiveData<String> extendedCanTelemetry = new MutableLiveData<>("N/A");

    private final BluetoothManager bluetoothManager;
    private final ExtendedCanManager extendedCanManager;
    private final ResponseParser responseParser;

    private final ObdCommand rpmCommand;
    private final ObdCommand speedCommand;
    private final ObdCommand coolantCommand;
    private final ObdCommand oilCommand;
    private final ObdCommand dtcCommand;
    private final ClearDtcCommand clearDtcCommand;

    private ScheduledExecutorService scheduler;
    private final ExecutorService commandExecutor;
    private String selectedVehicleBrand = "SAE Standard";
    private volatile boolean isBusyWithPriorityCommand = false;

    public DashboardViewModel() {
        this.bluetoothManager = new BluetoothManager();
        this.extendedCanManager = new ExtendedCanManager(bluetoothManager);
        this.responseParser = new ResponseParser();

        this.rpmCommand = new EngineRpmCommand();
        this.speedCommand = new VehicleSpeedCommand();
        this.coolantCommand = new CoolantTemperatureCommand();
        this.oilCommand = new EngineTemperatureCommand();
        this.dtcCommand = new ReadDtcCommand();
        this.clearDtcCommand = new ClearDtcCommand();

        this.commandExecutor = Executors.newSingleThreadExecutor();
    }

    public LiveData<DiagnosticState> getUiState() { return uiState; }
    public LiveData<String> getRpmTelemetry() { return rpmTelemetry; }
    public LiveData<String> getSpeedTelemetry() { return speedTelemetry; }
    public LiveData<String> getCoolantTelemetry() { return coolantTelemetry; }
    public LiveData<String> getOilTelemetry() { return oilTelemetry; }
    public LiveData<List<DtcInfo>> getDetailedDtcs() { return detailedDtcs; }
    public LiveData<String> getDtcClearConfirmation() { return dtcClearConfirmation; }
    public LiveData<String> getExtendedCanTelemetry() { return extendedCanTelemetry; }

    public void setVehicleBrand(String brand) {
        if (brand != null && !brand.trim().isEmpty()) {
            this.selectedVehicleBrand = brand.trim().toUpperCase();
        }
    }

    public void establishVehicleSession(String macAddress) {
        uiState.setValue(DiagnosticState.CONNECTING);

        bluetoothManager.connect(macAddress, new BluetoothManager.ConnectionCallback() {
            @Override
            public void onSuccess() {
                uiState.postValue(DiagnosticState.CONNECTED_READY);
                startTelemetryStreamLoop();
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

    public void queryExtendedCanParameter(String header, boolean is29Bit, ObdCommand customCommand) {
        if (!bluetoothManager.isConnected() || customCommand == null) {
            return;
        }

        isBusyWithPriorityCommand = true;
        responseParser.registerDynamicCommand(customCommand);

        commandExecutor.execute(() -> {
            try {
                boolean configured = is29Bit
                        ? extendedCanManager.configureExtended29BitCan(header, null)
                        : extendedCanManager.configureStandard11BitCan(header, null);

                if (configured) {
                    String rawFrame = extendedCanManager.executeRawCanFrame(customCommand.getRawCommand());
                    String sanitized = responseParser.sanitize(rawFrame);
                    String strippedBody = responseParser.stripCanHeader(sanitized, is29Bit);
                    String decodedValue = responseParser.dispatchAndParse(customCommand.getRawCommand(), strippedBody);
                    extendedCanTelemetry.postValue(customCommand.getMetricName() + ": " + decodedValue + " " + customCommand.getMeasurementUnit());
                }
                extendedCanManager.resetToDefaultObdBroadcast();
            } catch (Exception e) {
                extendedCanTelemetry.postValue("Extended Frame Read Error");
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
                rpmTelemetry.postValue(responseParser.dispatchAndParse(rpmCommand.getRawCommand(), rpmRaw));

                String speedRaw = executeTransaction(out, in, speedCommand.getRawCommand());
                speedTelemetry.postValue(responseParser.dispatchAndParse(speedCommand.getRawCommand(), speedRaw));

                String coolantRaw = executeTransaction(out, in, coolantCommand.getRawCommand());
                coolantTelemetry.postValue(responseParser.dispatchAndParse(coolantCommand.getRawCommand(), coolantRaw));

                String oilRaw = executeTransaction(out, in, oilCommand.getRawCommand());
                oilTelemetry.postValue(responseParser.dispatchAndParse(oilCommand.getRawCommand(), oilRaw));

                String dtcRaw = executeTransaction(out, in, dtcCommand.getRawCommand());
                String cleanedDtcHex = responseParser.sanitize(dtcRaw);
                if (!responseParser.isErrorFrame(cleanedDtcHex) && cleanedDtcHex.contains("43")) {
                    int index43 = cleanedDtcHex.indexOf("43");
                    String payload = cleanedDtcHex.substring(index43 + 2);
                    List<DtcInfo> parsedDtcs = DtcDecoder.decodeDtcPayloadWithDescriptions(payload, selectedVehicleBrand);
                    detailedDtcs.postValue(parsedDtcs);
                }

            } catch (Exception e) {
                handleSessionFailure();
            }
        }, 0, 300, TimeUnit.MILLISECONDS);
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