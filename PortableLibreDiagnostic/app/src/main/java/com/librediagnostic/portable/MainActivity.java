package com.librediagnostic.portable.presentation.dashboard;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.librediagnostic.portable.core.bluetooth.DiagnosticState;
import com.librediagnostic.portable.core.parser.BrandSpecificCommand;
import com.librediagnostic.portable.core.parser.DtcInfo;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private DashboardViewModel viewModel;
    private TextView tvStatus;
    private TextView tvRpmValue;
    private TextView tvSpeedValue;
    private TextView tvCoolantValue;
    private TextView tvOilValue;
    private TextView tvExtendedData;
    private TextView tvDtcList;
    private Button btnClearDtcs;
    private Button btnReadExtendedCan;
    private ProgressBar loadingIndicator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setupViewLayouts();

        viewModel = new ViewModelProvider(this).get(DashboardViewModel.class);
        viewModel.setVehicleBrand("VAG");

        viewModel.getUiState().observe(this, this::renderUiState);
        viewModel.getRpmTelemetry().observe(this, rpm -> tvRpmValue.setText("Engine RPM: " + rpm + " rpm"));
        viewModel.getSpeedTelemetry().observe(this, speed -> tvSpeedValue.setText("Vehicle Speed: " + speed + " km/h"));
        viewModel.getCoolantTelemetry().observe(this, coolant -> tvCoolantValue.setText("Coolant Temp: " + coolant + " °C"));
        viewModel.getOilTelemetry().observe(this, oil -> tvOilValue.setText("Oil Temp: " + oil + " °C"));
        viewModel.getExtendedCanTelemetry().observe(this, ext -> tvExtendedData.setText("Extended ECU Data: " + ext));

        viewModel.getDetailedDtcs().observe(this, this::renderDtcCodes);

        viewModel.getDtcClearConfirmation().observe(this, confirmationMessage -> {
            if (confirmationMessage != null && !confirmationMessage.isEmpty()) {
                Toast.makeText(this, confirmationMessage, Toast.LENGTH_LONG).show();
                tvStatus.setText(confirmationMessage);
            }
        });

        btnClearDtcs.setOnClickListener(v -> showClearDtcConfirmationDialog());

        btnReadExtendedCan.setOnClickListener(v -> {
            BrandSpecificCommand customDpfCommand = new BrandSpecificCommand(
                    "18DA10F1",
                    "221A04",
                    "DPF Soot Load (29-bit)",
                    "g"
            );
            viewModel.queryExtendedCanParameter("18DA10F1", true, customDpfCommand);
        });

        viewModel.establishVehicleSession("00:11:22:33:44:55");
    }

    private void showClearDtcConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Clear Diagnostic Trouble Codes")
                .setMessage("Are you sure you want to clear all active DTCs and reset the Check Engine Light (MIL)?")
                .setPositiveButton("Confirm Clear", (dialog, which) -> viewModel.clearVehicleDtcs())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void renderUiState(DiagnosticState state) {
        if (state == null) return;

        tvStatus.setText("System Connection Profile: " + state.getUserFriendlyLabel());

        switch (state) {
            case CONNECTING:
            case INITIALIZING:
                loadingIndicator.setVisibility(View.VISIBLE);
                btnClearDtcs.setEnabled(false);
                btnReadExtendedCan.setEnabled(false);
                break;
            case CONNECTED_READY:
            case STREAMING:
                loadingIndicator.setVisibility(View.GONE);
                btnClearDtcs.setEnabled(true);
                btnReadExtendedCan.setEnabled(true);
                break;
            case DISCONNECTED:
            case ERROR:
            default:
                loadingIndicator.setVisibility(View.GONE);
                btnClearDtcs.setEnabled(false);
                btnReadExtendedCan.setEnabled(false);
                break;
        }
    }

    private void renderDtcCodes(List<DtcInfo> dtcs) {
        if (dtcs == null || dtcs.isEmpty()) {
            tvDtcList.setText("Active Fault Codes: Clear (No DTCs)");
            return;
        }

        StringBuilder builder = new StringBuilder("Active Fault Codes Detected (" + dtcs.size() + "):\n\n");
        for (DtcInfo info : dtcs) {
            builder.append("• ").append(info.getCode())
                    .append(" [").append(info.getManufacturer()).append("]\n")
                    .append("  System: ").append(info.getSystemCategory()).append("\n")
                    .append("  Description: ").append(info.getDescription()).append("\n\n");
        }
        tvDtcList.setText(builder.toString());
    }

    private void setupViewLayouts() {
        ScrollView scrollView = new ScrollView(this);
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(32, 32, 32, 32);

        tvStatus = new TextView(this);
        tvRpmValue = new TextView(this);
        tvSpeedValue = new TextView(this);
        tvCoolantValue = new TextView(this);
        tvOilValue = new TextView(this);
        tvExtendedData = new TextView(this);
        tvDtcList = new TextView(this);
        loadingIndicator = new ProgressBar(this, null, android.R.attr.progressBarStyleLarge);

        btnClearDtcs = new Button(this);
        btnClearDtcs.setText("Clear Active DTCs (Mode 04)");

        btnReadExtendedCan = new Button(this);
        btnReadExtendedCan.setText("Query 29-Bit Extended Frame");

        container.addView(loadingIndicator);
        container.addView(tvStatus);
        container.addView(tvRpmValue);
        container.addView(tvSpeedValue);
        container.addView(tvCoolantValue);
        container.addView(tvOilValue);
        container.addView(tvExtendedData);
        container.addView(btnReadExtendedCan);
        container.addView(btnClearDtcs);
        container.addView(tvDtcList);

        scrollView.addView(container);
        setContentView(scrollView);
    }
}