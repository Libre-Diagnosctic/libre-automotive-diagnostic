package com.librediagnostic.portable.presentation.dashboard;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.librediagnostic.portable.core.bluetooth.BluetoothManager;
import com.librediagnostic.portable.core.bluetooth.DiagnosticState;
import com.librediagnostic.portable.core.parser.EngineRpmCommand;
import com.librediagnostic.portable.core.parser.VehicleSpeedCommand;
import com.librediagnostic.portable.core.parser.CoolantTemperatureCommand;
import com.librediagnostic.portable.core.parser.EngineTemperatureCommand;
import com.librediagnostic.portable.core.parser.ReadDtcCommand;
import com.librediagnostic.portable.core.parser.DtcDecoder;
import com.librediagnostic.portable.core.parser.ObdCommand;
import com.librediagnostic.portable.core.parser.ResponseParser;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Enhanced Architectural StateHolder responsible for coordinating multi-PID parameters background execution loops,
 * managing continuous telemetry schedules, and exposing expanded reactive UI streams.
 */
public class DashboardViewModel extends ViewModel {

    private final MutableLiveData<DiagnosticState> uiState = new MutableLiveData<>(DiagnosticState.DISCONNECTED);
    private final MutableLiveData<String> rpmTelemetry = new MutableLiveData<>("0");
    private final MutableLiveData<String> speedTelemetry = new MutableLiveData<>("0");
    private final MutableLiveData<String> coolantTelemetry = new MutableLiveData<>("0");
    private final MutableLiveData<String> oilTelemetry = new MutableLiveData<>("0");
    private final MutableLiveData<List<String>> activeDtcs = new MutableLiveData<>(new ArrayList<>());

    private final BluetoothManager bluetoothManager;
    private final ResponseParser responseParser;

    private final ObdCommand rpmCommand;
    private final ObdCommand speedCommand;
    private final ObdCommand coolantCommand;
    private final ObdCommand oilCommand;
    private final ObdCommand dtcCommand;

    private ScheduledExecutorService scheduler;

    public DashboardViewModel() {
        this.bluetoothManager = new BluetoothManager();
        this.responseParser = new ResponseParser();

        this.rpmCommand = new EngineRpmCommand();
        this.speedCommand = new VehicleSpeedCommand();
        this.coolantCommand = new CoolantTemperatureCommand();
        this.oilCommand = new EngineTemperatureCommand();
        this.dtcCommand = new ReadDtcCommand();
    }

    public LiveData<DiagnosticState> getUiState() { return uiState; }
    public LiveData<String> getRpmTelemetry() { return rpmTelemetry; }
    public LiveData<String> getSpeedTelemetry() { return speedTelemetry; }
    public LiveData<String> getCoolantTelemetry() { return coolantTelemetry; }
    public LiveData<String> getOilTelemetry() { return oilTelemetry; }
    public LiveData<List<String>> getActiveDtcs() { return activeDtcs; }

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

    private void startTelemetryStreamLoop() {
        uiState.postValue(DiagnosticState.STREAMING);
        scheduler = Executors.newSingleThreadScheduledExecutor();

        // Dynamic cycle executor sweeping through standard requirements sequentially
        scheduler.scheduleAtFixedRate(() -> {
            if (!bluetoothManager.isConnected()) {
                handleSessionFailure();
                return;
            }

            try {
                OutputStream out = bluetoothManager.getOutputStream();
                InputStream in = bluetoothManager.getInputStream();

                // 1. Query & Parse RPM
                String rpmRaw = executeTransaction(out, in, rpmCommand.getRawCommand());
                rpmTelemetry.postValue(responseParser.dispatchAndParse(rpmCommand.getRawCommand(), rpmRaw));

                // 2. Query & Parse Speed
                String speedRaw = executeTransaction(out, in, speedCommand.getRawCommand());
                speedTelemetry.postValue(responseParser.dispatchAndParse(speedCommand.getRawCommand(), speedRaw));

                // 3. Query & Parse Coolant
                String coolantRaw = executeTransaction(out, in, coolantCommand.getRawCommand());
                coolantTelemetry.postValue(responseParser.dispatchAndParse(coolantCommand.getRawCommand(), coolantRaw));

                // 4. Query & Parse Oil Temperature
                String oilRaw = executeTransaction(out, in, oilCommand.getRawCommand());
                oilTelemetry.postValue(responseParser.dispatchAndParse(oilCommand.getRawCommand(), oilRaw));

                // 5. Check Active DTCs
                String dtcRaw = executeTransaction(out, in, dtcCommand.getRawCommand());
                String cleanedDtcHex = responseParser.sanitize(dtcRaw);
                if (!responseParser.isErrorFrame(cleanedDtcHex) && cleanedDtcHex.startsWith("43")) {
                    List<String> parsedCodes = DtcDecoder.decodeDtcPayload(cleanedDtcHex.substring(2));
                    activeDtcs.postValue(parsedCodes);
                }

            } catch (Exception e) {
                handleSessionFailure();
            }
        }, 0, 250, TimeUnit.MILLISECONDS);
    }

    private String executeTransaction(OutputStream out, InputStream in, String cmd) throws Exception {
        out.write((cmd + "\r").getBytes());
        out.flush();

        byte[] buffer = new byte[256];
        int bytesRead = in.read(buffer);
        if (bytesRead > 0) {
            return new String(buffer, 0, bytesRead);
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
        activeDtcs.postValue(new ArrayList<>());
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
        bluetoothManager.disconnect();
    }
}
