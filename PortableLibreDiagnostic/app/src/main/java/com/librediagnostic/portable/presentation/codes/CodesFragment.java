package com.librediagnostic.portable.presentation.codes;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.librediagnostic.portable.core.bluetooth.DiagnosticState;
import com.librediagnostic.portable.core.parser.DtcInfo;
import com.librediagnostic.portable.presentation.dashboard.DashboardViewModel;
import java.util.List;

public class CodesFragment extends Fragment {

    private DashboardViewModel viewModel;
    private TextView tvHeaderStatus;
    private TextView tvFaultCounter;
    private LinearLayout dtcCardsContainer;
    private Button btnClearCodes;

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
        tvTitle.setText("Diagnostic Trouble Codes (DTC)");
        tvTitle.setTextColor(Color.WHITE);
        tvTitle.setTextSize(22f);
        tvTitle.setTypeface(null, Typeface.BOLD);
        mainLayout.addView(tvTitle);

        tvHeaderStatus = new TextView(requireContext());
        tvHeaderStatus.setText("ECU Fault Memory Status: Waiting...");
        tvHeaderStatus.setTextColor(Color.parseColor("#B0BEC5"));
        tvHeaderStatus.setTextSize(14f);
        tvHeaderStatus.setPadding(0, 8, 0, 16);
        mainLayout.addView(tvHeaderStatus);

        tvFaultCounter = new TextView(requireContext());
        tvFaultCounter.setText("Active Faults: 0");
        tvFaultCounter.setTextColor(Color.parseColor("#81C784"));
        tvFaultCounter.setTextSize(16f);
        tvFaultCounter.setTypeface(null, Typeface.BOLD);
        tvFaultCounter.setPadding(0, 0, 0, 20);
        mainLayout.addView(tvFaultCounter);

        btnClearCodes = new Button(requireContext());
        btnClearCodes.setText("Clear Active DTCs & Reset MIL (Mode 04)");
        btnClearCodes.setBackgroundColor(Color.parseColor("#C62828"));
        btnClearCodes.setTextColor(Color.WHITE);
        btnClearCodes.setPadding(24, 20, 24, 20);
        LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        btnParams.setMargins(0, 0, 0, 28);
        btnClearCodes.setLayoutParams(btnParams);
        mainLayout.addView(btnClearCodes);

        dtcCardsContainer = new LinearLayout(requireContext());
        dtcCardsContainer.setOrientation(LinearLayout.VERTICAL);
        mainLayout.addView(dtcCardsContainer);

        rootScroll.addView(mainLayout);
        return rootScroll;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(DashboardViewModel.class);

        viewModel.getUiState().observe(getViewLifecycleOwner(), state -> {
            if (state == null) return;
            tvHeaderStatus.setText("Connection State: " + state.getUserFriendlyLabel());
            btnClearCodes.setEnabled(state == DiagnosticState.CONNECTED_READY || state == DiagnosticState.STREAMING);
        });

        viewModel.getDetailedDtcs().observe(getViewLifecycleOwner(), this::renderDtcCards);

        viewModel.getDtcClearConfirmation().observe(getViewLifecycleOwner(), confirmation -> {
            if (confirmation != null && !confirmation.isEmpty()) {
                Toast.makeText(requireContext(), confirmation, Toast.LENGTH_LONG).show();
                tvHeaderStatus.setText(confirmation);
            }
        });

        btnClearCodes.setOnClickListener(v -> confirmAndClearDtcs());
    }

    private void confirmAndClearDtcs() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Confirm DTC Memory Erase")
                .setMessage("This action executes OBD-II Service 04, clearing all stored trouble codes, freeze frames, and extinguishing the Check Engine Light (MIL). Proceed?")
                .setPositiveButton("Erase DTCs", (dialog, which) -> viewModel.clearVehicleDtcs())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void renderDtcCards(List<DtcInfo> dtcs) {
        dtcCardsContainer.removeAllViews();

        if (dtcs == null || dtcs.isEmpty()) {
            tvFaultCounter.setText("Active Faults: 0 (System Healthy)");
            tvFaultCounter.setTextColor(Color.parseColor("#81C784"));

            TextView emptyBanner = new TextView(requireContext());
            emptyBanner.setText("No active or confirmed diagnostic trouble codes reported by vehicle ECUs.");
            emptyBanner.setTextColor(Color.parseColor("#9E9E9E"));
            emptyBanner.setTextSize(15f);
            emptyBanner.setPadding(24, 32, 24, 32);
            emptyBanner.setBackgroundColor(Color.parseColor("#1E1E1E"));
            dtcCardsContainer.addView(emptyBanner);
            return;
        }

        tvFaultCounter.setText("Active Faults Detected: " + dtcs.size());
        tvFaultCounter.setTextColor(Color.parseColor("#EF5350"));

        for (DtcInfo info : dtcs) {
            LinearLayout card = new LinearLayout(requireContext());
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackgroundColor(Color.parseColor("#1E1E1E"));
            card.setPadding(24, 20, 24, 20);
            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            cardParams.setMargins(0, 0, 0, 16);
            card.setLayoutParams(cardParams);

            TextView tvCodeHeader = new TextView(requireContext());
            tvCodeHeader.setText(info.getCode() + "  •  " + info.getManufacturer());
            tvCodeHeader.setTextColor(info.isManufacturerSpecific() ? Color.parseColor("#FFB74D") : Color.parseColor("#EF5350"));
            tvCodeHeader.setTextSize(18f);
            tvCodeHeader.setTypeface(null, Typeface.BOLD);

            TextView tvSystem = new TextView(requireContext());
            tvSystem.setText("Subsystem: " + info.getSystemCategory());
            tvSystem.setTextColor(Color.parseColor("#90CAF9"));
            tvSystem.setTextSize(13f);
            tvSystem.setPadding(0, 4, 0, 8);

            TextView tvDesc = new TextView(requireContext());
            tvDesc.setText(info.getDescription());
            tvDesc.setTextColor(Color.WHITE);
            tvDesc.setTextSize(15f);

            card.addView(tvCodeHeader);
            card.addView(tvSystem);
            card.addView(tvDesc);
            dtcCardsContainer.addView(card);
        }
    }
}
