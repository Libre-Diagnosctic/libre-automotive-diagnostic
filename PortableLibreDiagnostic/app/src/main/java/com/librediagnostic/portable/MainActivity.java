package com.librediagnostic.portable;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.librediagnostic.portable.presentation.codes.CodesFragment;
import com.librediagnostic.portable.presentation.dashboard.DashboardFragment;
import com.librediagnostic.portable.presentation.dashboard.DashboardViewModel;
import com.librediagnostic.portable.presentation.logs.LogsFragment;
import com.librediagnostic.portable.presentation.settings.SettingsFragment;

public class MainActivity extends AppCompatActivity {

    private static final String DEFAULT_ELM_MAC = "00:11:22:33:44:55";
    private static final int CONTAINER_ID = 0x1001;

    private DashboardViewModel viewModel;
    private Button tabDashboard;
    private Button tabCodes;
    private Button tabSettings;
    private Button tabLogs;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout rootContainer = new LinearLayout(this);
        rootContainer.setOrientation(LinearLayout.VERTICAL);
        rootContainer.setBackgroundColor(Color.parseColor("#121212"));

        FrameLayout fragmentHost = new FrameLayout(this);
        fragmentHost.setId(CONTAINER_ID);
        LinearLayout.LayoutParams hostParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1.0f
        );
        fragmentHost.setLayoutParams(hostParams);
        rootContainer.addView(fragmentHost);

        LinearLayout navBar = new LinearLayout(this);
        navBar.setOrientation(LinearLayout.HORIZONTAL);
        navBar.setBackgroundColor(Color.parseColor("#1C1C1C"));
        navBar.setPadding(8, 8, 8, 12);
        navBar.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams navParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        navBar.setLayoutParams(navParams);

        tabDashboard = createNavButton("Live");
        tabCodes = createNavButton("DTCs");
        tabSettings = createNavButton("Brand/Cfg");
        tabLogs = createNavButton("Logs");

        navBar.addView(tabDashboard);
        navBar.addView(tabCodes);
        navBar.addView(tabSettings);
        navBar.addView(tabLogs);
        rootContainer.addView(navBar);

        setContentView(rootContainer);

        viewModel = new ViewModelProvider(this).get(DashboardViewModel.class);

        tabDashboard.setOnClickListener(v -> switchTab(new DashboardFragment(), tabDashboard));
        tabCodes.setOnClickListener(v -> switchTab(new CodesFragment(), tabCodes));
        tabSettings.setOnClickListener(v -> switchTab(new SettingsFragment(), tabSettings));
        tabLogs.setOnClickListener(v -> switchTab(new LogsFragment(), tabLogs));

        if (savedInstanceState == null) {
            switchTab(new DashboardFragment(), tabDashboard);
            viewModel.establishVehicleSession(DEFAULT_ELM_MAC);
        }
    }

    private Button createNavButton(String label) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextSize(12f);
        button.setAllCaps(false);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1.0f
        );
        params.setMargins(4, 0, 4, 0);
        button.setLayoutParams(params);
        return button;
    }

    private void switchTab(Fragment targetFragment, Button activeTab) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(CONTAINER_ID, targetFragment)
                .commit();

        highlightTab(tabDashboard, tabDashboard == activeTab);
        highlightTab(tabCodes, tabCodes == activeTab);
        highlightTab(tabSettings, tabSettings == activeTab);
        highlightTab(tabLogs, tabLogs == activeTab);
    }

    private void highlightTab(Button tab, boolean selected) {
        if (selected) {
            tab.setBackgroundColor(Color.parseColor("#1565C0"));
            tab.setTextColor(Color.WHITE);
        } else {
            tab.setBackgroundColor(Color.parseColor("#2A2A2A"));
            tab.setTextColor(Color.parseColor("#B0BEC5"));
        }
    }
}
