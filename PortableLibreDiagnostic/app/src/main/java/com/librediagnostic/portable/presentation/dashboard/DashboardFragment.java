package com.librediagnostic.portable.presentation.dashboard;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.librediagnostic.portable.core.bluetooth.DiagnosticState;
import java.util.Map;

public class DashboardFragment extends Fragment {

    private DashboardViewModel viewModel;
    private TextView tvConnectionBanner;
    private TextView tvBrandProfileBanner;
    private TextView tvRpmValue;
    private TextView tvSpeedValue;
    private TextView tvCoolantValue;
    private TextView tvOilValue;
    private LinearLayout brandExtendedCardsContainer;
    private ProgressBar loadingSpinner;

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
        tvTitle.setText("Live Vehicle Telemetry Dashboard");
        tvTitle.setTextColor(Color.WHITE);
        tvTitle.setTextSize(22f);
        tvTitle.setTypeface(null, Typeface.BOLD);
        mainLayout.addView(tvTitle);

        loadingSpinner = new ProgressBar(requireContext(), null, android.R.attr.progressBarStyleHorizontal);
        loadingSpinner.setIndeterminate(true);
        loadingSpinner.setVisibility(View.GONE);
        mainLayout.addView(loadingSpinner);

        tvConnectionBanner = new TextView(requireContext());
        tvConnectionBanner.setText("Status: Disconnected");
        tvConnectionBanner.setTextColor(Color.parseColor("#FFB74D"));
        tvConnectionBanner.setTextSize(14f);
        tvConnectionBanner.setPadding(0, 8, 0, 4);
        mainLayout.addView(tvConnectionBanner);

        tvBrandProfileBanner = new TextView(requireContext());
        tvBrandProfileBanner.setText("Active Profile: SAE STANDARD");
        tvBrandProfileBanner.setTextColor(Color.parseColor("#90CAF9"));
        tvBrandProfileBanner.setTextSize(14f);
        tvBrandProfileBanner.setTypeface(null, Typeface.BOLD);
        tvBrandProfileBanner.setPadding(0, 0, 0, 20);
        mainLayout.addView(tvBrandProfileBanner);

        // Standard SAE J1979 Telemetry Grid (2x2 Cards)
        TextView tvStandardSection = new TextView(requireContext());
        tvStandardSection.setText("STANDARD OBD-II POWERTRAIN METRICS");
        tvStandardSection.setTextColor(Color.parseColor("#9E9E9E"));
        tvStandardSection.setTextSize(12f);
        tvStandardSection.setTypeface(null, Typeface.BOLD);
        tvStandardSection.setPadding(0, 0, 0, 12);
        mainLayout.addView(tvStandardSection);

        LinearLayout row1 = new LinearLayout(requireContext());
        row1.setOrientation(LinearLayout.HORIZONTAL);
        tvRpmValue = createMetricCard(row1, "ENGINE RPM", "0", "rpm", "#4FC3F7", true);
        tvSpeedValue = createMetricCard(row1, "VEHICLE SPEED", "0", "km/h", "#81C784", false);
        mainLayout.addView(row1);

        LinearLayout row2 = new LinearLayout(requireContext());
        row2.setOrientation(LinearLayout.HORIZONTAL);
        tvCoolantValue = createMetricCard(row2, "COOLANT TEMP", "0", "°C", "#FFB74D", true);
        tvOilValue = createMetricCard(row2, "ENGINE OIL TEMP", "0", "°C", "#E57373", false);
        mainLayout.addView(row2);

        // Brand-Specific Extended Parameters Section (Milestone L)
        TextView tvExtendedSection = new TextView(requireContext());
        tvExtendedSection.setText("MANUFACTURER-SPECIFIC EXTENDED PARAMETERS (UDS / CAN)");
        tvExtendedSection.setTextColor(Color.parseColor("#9E9E9E"));
        tvExtendedSection.setTextSize(12f);
        tvExtendedSection.setTypeface(null, Typeface.BOLD);
        tvExtendedSection.setPadding(0, 24, 0, 12);
        mainLayout.addView(tvExtendedSection);

        brandExtendedCardsContainer = new LinearLayout(requireContext());
        brandExtendedCardsContainer.setOrientation(LinearLayout.VERTICAL);
        mainLayout.addView(brandExtendedCardsContainer);

        rootScroll.addView(mainLayout);
        return rootScroll;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(DashboardViewModel.class);

        viewModel.getUiState().observe(getViewLifecycleOwner(), this::renderConnectionState);
        viewModel.getActiveBrandLiveData().observe(getViewLifecycleOwner(), brand ->
                tvBrandProfileBanner.setText("Active Profile: " + brand)
        );

        viewModel.getRpmTelemetry().observe(getViewLifecycleOwner(), rpm -> tvRpmValue.setText(rpm));
        viewModel.getSpeedTelemetry().observe(getViewLifecycleOwner(), speed -> tvSpeedValue.setText(speed));
        viewModel.getCoolantTelemetry().observe(getViewLifecycleOwner(), coolant -> tvCoolantValue.setText(coolant));
        viewModel.getOilTelemetry().observe(getViewLifecycleOwner(), oil -> tvOilValue.setText(oil));

        viewModel.getBrandExtendedLiveMetrics().observe(getViewLifecycleOwner(), this::renderExtendedMetrics);
    }

    private void renderConnectionState(DiagnosticState state) {
        if (state == null) return;
        tvConnectionBanner.setText("Connection Status: " + state.getUserFriendlyLabel());

        switch (state) {
            case CONNECTING:
            case INITIALIZING:
                loadingSpinner.setVisibility(View.VISIBLE);
                tvConnectionBanner.setTextColor(Color.parseColor("#FFB74D"));
                break;
            case CONNECTED_READY:
            case STREAMING:
                loadingSpinner.setVisibility(View.GONE);
                tvConnectionBanner.setTextColor(Color.parseColor("#81C784"));
                break;
            case DISCONNECTED:
            case ERROR:
            default:
                loadingSpinner.setVisibility(View.GONE);
                tvConnectionBanner.setTextColor(Color.parseColor("#EF5350"));
                break;
        }
    }

    private void renderExtendedMetrics(Map<String, String> extendedMetrics) {
        brandExtendedCardsContainer.removeAllViews();

        if (extendedMetrics == null || extendedMetrics.isEmpty()) {
            TextView tvPlaceholder = new TextView(requireContext());
            tvPlaceholder.setText("No manufacturer-specific PIDs selected. Configure a vehicle brand in Settings to stream extended ECU parameters.");
            tvPlaceholder.setTextColor(Color.parseColor("#9E9E9E"));
            tvPlaceholder.setTextSize(14f);
            tvPlaceholder.setBackgroundColor(Color.parseColor("#1E1E1E"));
            tvPlaceholder.setPadding(24, 24, 24, 24);
            brandExtendedCardsContainer.addView(tvPlaceholder);
            return;
        }

        for (Map.Entry<String, String> entry : extendedMetrics.entrySet()) {
            LinearLayout card = new LinearLayout(requireContext());
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setBackgroundColor(Color.parseColor("#1E1E1E"));
            card.setPadding(24, 20, 24, 20);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(0, 0, 0, 12);
            card.setLayoutParams(params);

            TextView tvParamName = new TextView(requireContext());
            tvParamName.setText(entry.getKey());
            tvParamName.setTextColor(Color.WHITE);
            tvParamName.setTextSize(15f);
            tvParamName.setLayoutParams(new LinearLayout.LayoutParams(
                    0,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    1.0f
            ));

            TextView tvParamVal = new TextView(requireContext());
            tvParamVal.setText(entry.getValue());
            tvParamVal.setTextColor(Color.parseColor("#CE93D8"));
            tvParamVal.setTextSize(17f);
            tvParamVal.setTypeface(null, Typeface.BOLD);

            card.addView(tvParamName);
            card.addView(tvParamVal);
            brandExtendedCardsContainer.addView(card);
        }
    }

    private TextView createMetricCard(LinearLayout parentRow, String title, String initialVal, String unit, String accentHex, boolean isLeft) {
        LinearLayout card = new LinearLayout(requireContext());
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundColor(Color.parseColor("#1E1E1E"));
        card.setPadding(24, 24, 24, 24);

        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1.0f
        );
        cardParams.setMargins(isLeft ? 0 : 8, 0, isLeft ? 8 : 0, 16);
        card.setLayoutParams(cardParams);

        TextView tvLabel = new TextView(requireContext());
        tvLabel.setText(title);
        tvLabel.setTextColor(Color.parseColor("#B0BEC5"));
        tvLabel.setTextSize(12f);
        tvLabel.setTypeface(null, Typeface.BOLD);

        TextView tvValue = new TextView(requireContext());
        tvValue.setText(initialVal);
        tvValue.setTextColor(Color.parseColor(accentHex));
        tvValue.setTextSize(32f);
        tvValue.setTypeface(null, Typeface.BOLD);
        tvValue.setPadding(0, 8, 0, 4);
        TextView tvUnit = new TextView(requireContext());
        tvUnit.setText(unit);
        tvUnit.setTextColor(Color.parseColor("#78909C"));
        tvUnit.setTextSize(13f);
        card.addView(tvLabel);
        card.addView(tvValue);
        card.addView(tvUnit);
        parentRow.addView(card);
        return tvValue;
    }
}