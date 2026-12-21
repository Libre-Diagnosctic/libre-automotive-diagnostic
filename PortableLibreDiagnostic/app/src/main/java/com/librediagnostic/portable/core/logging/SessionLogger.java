package com.librediagnostic.portable.core.logging;

import android.content.Context;
import android.os.Environment;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SessionLogger {

    private static final String CSV_HEADER = "Timestamp_ISO,Vehicle_Brand,Engine_RPM,Vehicle_Speed_KMH,Coolant_Temp_C,Oil_Temp_C,Brand_Specific_Metrics,Active_DTCs";
    private static final int MAX_BUFFER_ENTRIES = 10000;

    private final List<TelemetryLogEntry> sessionEntries;
    private boolean isRecording;
    private long sessionStartTime;
    private String currentSessionId;

    public SessionLogger() {
        this.sessionEntries = Collections.synchronizedList(new ArrayList<>());
        this.isRecording = true;
        startNewSession();
    }

    public synchronized void startNewSession() {
        sessionEntries.clear();
        sessionStartTime = System.currentTimeMillis();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US);
        currentSessionId = "DIAG_SESSION_" + sdf.format(new Date(sessionStartTime));
        isRecording = true;
    }

    public synchronized void recordEntry(TelemetryLogEntry entry) {
        if (!isRecording || entry == null) {
            return;
        }
        if (sessionEntries.size() >= MAX_BUFFER_ENTRIES) {
            sessionEntries.remove(0);
        }
        sessionEntries.add(entry);
    }

    public void setRecording(boolean recording) {
        this.isRecording = recording;
    }

    public boolean isRecording() {
        return isRecording;
    }

    public int getEntryCount() {
        return sessionEntries.size();
    }

    public String getCurrentSessionId() {
        return currentSessionId;
    }

    public List<TelemetryLogEntry> getSnapshotEntries() {
        synchronized (sessionEntries) {
            return new ArrayList<>(sessionEntries);
        }
    }

    public synchronized void clearLogs() {
        sessionEntries.clear();
    }

    public String buildCsvPayload() {
        List<TelemetryLogEntry> snapshot = getSnapshotEntries();
        StringBuilder csvBuilder = new StringBuilder();
        csvBuilder.append(CSV_HEADER).append("\n");

        for (TelemetryLogEntry entry : snapshot) {
            csvBuilder.append(entry.toCsvRow()).append("\n");
        }
        return csvBuilder.toString();
    }

    public String buildJsonPayload() {
        List<TelemetryLogEntry> snapshot = getSnapshotEntries();
        StringBuilder jsonBuilder = new StringBuilder();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ", Locale.US);

        jsonBuilder.append("{\n");
        jsonBuilder.append("  \"session_metadata\": {\n");
        jsonBuilder.append("    \"session_id\": \"").append(currentSessionId).append("\",\n");
        jsonBuilder.append("    \"exported_at\": \"").append(sdf.format(new Date())).append("\",\n");
        jsonBuilder.append("    \"total_frames\": ").append(snapshot.size()).append("\n");
        jsonBuilder.append("  },\n");
        jsonBuilder.append("  \"telemetry_frames\": [\n");

        for (int i = 0; i < snapshot.size(); i++) {
            jsonBuilder.append(snapshot.get(i).toJsonObject(4));
            if (i < snapshot.size() - 1) {
                jsonBuilder.append(",");
            }
            jsonBuilder.append("\n");
        }

        jsonBuilder.append("  ]\n");
        jsonBuilder.append("}\n");
        return jsonBuilder.toString();
    }

    public File exportToCsvFile(Context context) throws IOException {
        if (context == null) {
            throw new IOException("Application context is required for storage access.");
        }
        File exportDir = resolveExportDirectory(context);
        File csvFile = new File(exportDir, currentSessionId + ".csv");

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(csvFile), StandardCharsets.UTF_8))) {
            writer.write(buildCsvPayload());
            writer.flush();
        }
        return csvFile;
    }

    public File exportToJsonFile(Context context) throws IOException {
        if (context == null) {
            throw new IOException("Application context is required for storage access.");
        }
        File exportDir = resolveExportDirectory(context);
        File jsonFile = new File(exportDir, currentSessionId + ".json");

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(jsonFile), StandardCharsets.UTF_8))) {
            writer.write(buildJsonPayload());
            writer.flush();
        }
        return jsonFile;
    }

    private File resolveExportDirectory(Context context) throws IOException {
        File baseDir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS);
        if (baseDir == null) {
            baseDir = context.getFilesDir();
        }
        File logsFolder = new File(baseDir, "LibreDiagnosticLogs");
        if (!logsFolder.exists() && !logsFolder.mkdirs()) {
            throw new IOException("Failed to initialize export directory: " + logsFolder.getAbsolutePath());
        }
        return logsFolder;
    }
}
