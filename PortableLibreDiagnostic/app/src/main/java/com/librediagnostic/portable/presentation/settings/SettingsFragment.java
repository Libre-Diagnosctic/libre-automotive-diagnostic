package com.librediagnostic.portable.presentation.settings;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.librediagnostic.portable.core.parser.BrandParameterPreset;
import com.librediagnostic.portable.presentation.dashboard.DashboardViewModel;
import java.util.ArrayList;
import java.util.List;

public class SettingsFragment extends Fragment {

    private DashboardViewModel viewModel;
    private EditText etMacAddress;
    private EditText etPollingInterval;
    private Spinner spinnerBrand;
    private LinearLayout brandParametersContainer;
    private CheckBox cbEnableSessionLogging;
    private Button btnApplySettings;
    private Button btnReconnectAdapter;

    private final List<CheckBox> parameterCheckboxes = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        ScrollView rootScroll = new ScrollView(requireContext());
        rootScroll.setFillViewport(true);
        rootScroll.setBackgroundColor(Color.parseColor("#121212"));

        LinearLayout mainLayout = new LinearLayout(requireContext());
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setPadding(32, 32, 32, 32);

        TextView tvTitle = new TextView(requireContext());
        tvTitle.setText("Diagnostic & Protocol Settings");
        tvTitle.setTextColor(Color.WHITE);
        tvTitle.setTextSize(22f);
        tvTitle.setTypeface(null, Typeface.BOLD);
        tvTitle.setPadding(0, 0, 0, 24);
        mainLayout.addView(tvTitle);

        // Hardware MAC Address Section
        mainLayout.addView(buildSectionLabel("ELM327 Bluetooth Adapter MAC Address"));
        etMacAddress = new EditText(requireContext());
        etMacAddress.setText("00:11:22:33:44:55");
        etMacAddress.setTextColor(Color.WHITE);
        etMacAddress.setBackgroundColor(Color.parseColor("#1E1E1E"));
        etMacAddress.setPadding(24, 20, 24, 20);
        mainLayout.addView(etMacAddress);

        // Polling Frequency Section
        mainLayout.addView(buildSectionLabel("Telemetry Polling Interval (ms)"));
        etPollingInterval = new EditText(requireContext());
        etPollingInterval.setText("300");
        etPollingInterval.setTextColor(Color.WHITE);
        etPollingInterval.setBackgroundColor(Color.parseColor("#1E1E1E"));
        etPollingInterval.setPadding(24, 20, 24, 20);
        mainLayout.addView(etPollingInterval);

        // Manufacturer Brand Profile Section
        mainLayout.addView(buildSectionLabel("Vehicle Manufacturer Profile (UDS / Extended PIDs)"));
        spinnerBrand = new Spinner(requireContext());
        spinnerBrand.setBackgroundColor(Color.parseColor("#2C2C2C"));
        spinnerBrand.setPadding(16, 16, 16, 16);
        List<String> supportedBrands = BrandParameterPreset.getSupportedBrands();
        ArrayAdapter<String> brandAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_dropdown_item,
                supportedBrands
        );
        spinnerBrand.setAdapter(brandAdapter);
        mainLayout.addView(spinnerBrand);

        // Dynamic Brand-Specific Extended PIDs Checkboxes
        mainLayout.addView(buildSectionLabel("Active Manufacturer-Specific Extended Parameters"));
        brandParametersContainer = new LinearLayout(requireContext());
        brandParametersContainer.setOrientation(LinearLayout.VERTICAL);
        brandParametersContainer.setBackgroundColor(Color.parseColor("#1E1E1E"));
        brandParametersContainer.setPadding(20, 16, 20, 16);
        mainLayout.addView(brandParametersContainer);

        // Session Logging Toggle
        cbEnableSessionLogging = new CheckBox(requireContext());
        cbEnableSessionLogging.setText("Record Live Telemetry Session to Memory Buffer");
        cbEnableSessionLogging.setTextColor(Color.WHITE);
        cbEnableSessionLogging.setChecked(true);
        cbEnableSessionLogging.setPadding(0, 24, 0, 24);
        mainLayout.addView(cbEnableSessionLogging);

        // Action Buttons
        btnApplySettings = new Button(requireContext());
        btnApplySettings.setText("Apply Configuration & Active Parameters");
        btnApplySettings.setBackgroundColor(Color.parseColor("#1565C0"));
        btnApplySettings.setTextColor(Color.WHITE);
        LinearLayout.LayoutParams applyParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        applyParams.setMargins(0, 12, 0, 16);
        btnApplySettings.setLayoutParams(applyParams);
        mainLayout.addView(btnApplySettings);

        btnReconnectAdapter = new Button(requireContext());
        btnReconnectAdapter.setText("Reconnect ELM327 Hardware Session");
        btnReconnectAdapter.setBackgroundColor(Color.parseColor("#2E7D32"));
        btnReconnectAdapter.setTextColor(Color.WHITE);
        mainLayout.addView(btnReconnectAdapter);

        rootScroll.addView(mainLayout);
        return rootScroll;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(DashboardViewModel.class);

        spinnerBrand.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedBrand = (String) parent.getItemAtPosition(position);
                populateBrandParameters(selectedBrand);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        btnApplySettings.setOnClickListener(v -> applyConfiguration());

        btnReconnectAdapter.setOnClickListener(v -> {
            String mac = etMacAddress.getText().toString().trim();
            if (!mac.isEmpty()) {
                viewModel.establishVehicleSession(mac);
                Toast.makeText(requireContext(), "Initiating connection to " + mac, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void populateBrandParameters(String brand) {
        brandParametersContainer.removeAllViews();
        parameterCheckboxes.clear();

        List<BrandParameterPreset.ParameterDefinition> definitions = BrandParameterPreset.getParametersForBrand(brand);
        if (definitions.isEmpty()) {
            TextView tvEmpty = new TextView(requireContext());
            tvEmpty.setText("Standard SAE J1979 mode active. Select a manufacturer (VAG, BMW, Mercedes, Ford, PSA) to enable extended UDS parameters.");
            tvEmpty.setTextColor(Color.parseColor("#9E9E9E"));
            tvEmpty.setTextSize(13f);
            brandParametersContainer.addView(tvEmpty);
            return;
        }

        for (BrandParameterPreset.ParameterDefinition def : definitions) {
            CheckBox cb = new CheckBox(requireContext());
            cb.setText(def.getDisplayName() + " [" + def.getUdsCommand() + " | CAN: " + def.getCanHeader() + "]");
            cb.setTextColor(Color.WHITE);
            cb.setChecked(true);
            cb.setTag(def);
            parameterCheckboxes.add(cb);
            brandParametersContainer.addView(cb);
        }
    }

    private void applyConfiguration() {
        String selectedBrand = (String) spinnerBrand.getSelectedItem();
        viewModel.setVehicleBrand(selectedBrand);

        List<BrandParameterPreset.ParameterDefinition> activePresets = new ArrayList<>();
        for (CheckBox cb : parameterCheckboxes) {
            if (cb.isChecked() && cb.getTag() instanceof BrandParameterPreset.ParameterDefinition) {
                activePresets.add((BrandParameterPreset.ParameterDefinition) cb.getTag());
            }
        }
        viewModel.setActiveBrandParameters(activePresets);
        viewModel.setSessionLoggingEnabled(cbEnableSessionLogging.isChecked());

        try {
            long interval = Long.parseLong(etPollingInterval.getText().toString().trim());
            if (interval >= 100 && interval <= 5000) {
                viewModel.setPollingIntervalMs(interval);
            }
        } catch (NumberFormatException ignored) {
        }

        Toast.makeText(requireContext(), "Settings updated for " + selectedBrand + " (" + activePresets.size() + " extended PIDs)", Toast.LENGTH_SHORT).show();
    }

    private TextView buildSectionLabel(String text) {
        TextView label = new TextView(requireContext());
        label.setText(text);
        label.setTextColor(Color.parseColor("#90CAF9"));
        label.setTextSize(14f);
        label.setTypeface(null, Typeface.BOLD);
        label.setPadding(0, 20, 0, 8);
        return label;
    }
}
