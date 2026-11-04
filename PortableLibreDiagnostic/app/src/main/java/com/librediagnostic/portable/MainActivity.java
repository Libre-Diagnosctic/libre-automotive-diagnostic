package com.librediagnostic.portable.presentation.dashboard;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.librediagnostic.portable.core.bluetooth.DiagnosticState;
import java.util.List;

/**
 * Enhanced Presentation view controller subscribing to expanded multi-PID telemetry changes
 * and managing dynamic dashboard status rendering.
 */
public class MainActivity extends AppCompatActivity {

    private DashboardViewModel viewModel;
    private TextView tvStatus;
    private TextView tvRpmValue;
    private TextView tvSpeedValue;
    private TextView tvCoolantValue;
    private TextView tvOilValue;
    private TextView tvDtcList;
    private ProgressBar loadingIndicator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setupViewLayouts();

        viewModel = new ViewModelProvider(this).get(DashboardViewModel.class);

        // Core operational status subscription
        viewModel.getUiState().observe(this, this::renderUiState);

        // Expanded standard telemetry fields subscriptions
        viewModel.getRpmTelemetry().observe(this, rpm -> tvRpmValue.setText("Engine RPM: " + rpm + " rpm"));
        viewModel.getSpeedTelemetry().observe(this, speed -> tvSpeedValue.setText("Vehicle Speed: " + speed + " km/h"));
        viewModel.getCoolantTelemetry().observe(this, coolant -> tvCoolantValue.setText("Coolant Temp: " + coolant + " °C"));
        viewModel.getOilTelemetry().observe(this, oil -> tvOilValue.setText("Oil Temp: " + oil + " °C"));

        // Active DTC fault logging subscription
        viewModel.getActiveDtcs().observe(this, this::renderDtcCodes);

        // Initiate hardware scan and session loop against generic ELM327 address
        viewModel.establishVehicleSession("00:11:22:33:44:55");
    }

    private void renderUiState(DiagnosticState state) {
        if (state == null) return;

        tvStatus.setText("System Connection Profile: " + state.getUserFriendlyLabel());

        switch (state) {
            case CONNECTING:
            case INITIALIZING:
                loadingIndicator.setVisibility(View.VISIBLE);
                break;
            case CONNECTED_READY:
            case STREAMING:
                loadingIndicator.setVisibility(View.GONE);
                break;
            case DISCONNECTED:
            case ERROR:
            default:
                loadingIndicator.setVisibility(View.GONE);
                break;
        }
    }

    private void renderDtcCodes(List<String> dtcs) {
        if (dtcs == null || dtcs.isEmpty()) {
            tvDtcList.setText("Active Fault Codes: Clear (No DTCs)");
            return;
        }

        StringBuilder builder = new StringBuilder("Active Fault Codes Detected:\n");
        for (String code : dtcs) {
            builder.append("- ").append(code).append("\n");
        }
        tvDtcList.setText(builder.toString());
    }

    private void setupViewLayouts() {
        // Fallback programmatic configuration for continuous baseline verification
        tvStatus = new TextView(this);
        tvRpmValue = new TextView(this);
        tvSpeedValue = new TextView(this);
        tvCoolantValue = new TextView(this);
        tvOilValue = new TextView(this);
        tvDtcList = new TextView(this);
        loadingIndicator = new ProgressBar(this, null, android.R.attr.progressBarStyleLarge);

        setContentView(tvStatus);
    }
}
