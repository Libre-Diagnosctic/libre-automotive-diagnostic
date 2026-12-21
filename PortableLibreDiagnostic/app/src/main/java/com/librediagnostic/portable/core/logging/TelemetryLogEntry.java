package com.librediagnostic.portable.core.logging;

import com.librediagnostic.portable.core.parser.DtcInfo;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class TelemetryLogEntry {

    private final long timestampMillis;
    private final String formattedTimestamp;
    private final String vehicleBrand;
    private final String engineRpm;
    private final String vehicleSpeed;
    private final String coolantTemp;
    private final String oilTemp;
    private final Map<String, String> brandSpecificMetrics;
    private final List<String> activeDtcCodes;

    public TelemetryLogEntry(
            long timestampMillis,
            String vehicleBrand,
            String engineRpm,
            String vehicleSpeed,
            String coolantTemp,
            String oilTemp,
            Map<String, String> brandSpecificMetrics,
            List<DtcInfo> dtcInfos
    ) {
        this.timestampMillis = timestampMillis;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ", Locale.US);
        this.formattedTimestamp = sdf.format(new Date(timestampMillis));
        this.vehicleBrand = vehicleBrand != null ? vehicleBrand : "SAE Standard";
        this.engineRpm = engineRpm != null ? engineRpm : "0";
        this.vehicleSpeed = vehicleSpeed != null ? vehicleSpeed : "0";
        this.coolantTemp = coolantTemp != null ? coolantTemp : "0";
        this.oilTemp = oilTemp != null ? oilTemp : "0";

        if (brandSpecificMetrics != null) {
            this.brandSpecificMetrics = Collections.unmodifiableMap(new LinkedHashMap<>(brandSpecificMetrics));
        } else {
            this.brandSpecificMetrics = Collections.emptyMap();
        }

        List<String> extractedCodes = new ArrayList<>();
        if (dtcInfos != null) {
            for (DtcInfo info : dtcInfos) {
                extractedCodes.add(info.getCode());
            }
        }
        this.activeDtcCodes = Collections.unmodifiableList(extractedCodes);
    }

    public long getTimestampMillis() {
        return timestampMillis;
    }

    public String getFormattedTimestamp() {
        return formattedTimestamp;
    }

    public String getVehicleBrand() {
        return vehicleBrand;
    }

    public String getEngineRpm() {
        return engineRpm;
    }

    public String getVehicleSpeed() {
        return vehicleSpeed;
    }

    public String getCoolantTemp() {
        return coolantTemp;
    }

    public String getOilTemp() {
        return oilTemp;
    }

    public Map<String, String> getBrandSpecificMetrics() {
        return brandSpecificMetrics;
    }

    public List<String> getActiveDtcCodes() {
        return activeDtcCodes;
    }

    public String toCsvRow() {
        StringBuilder brandMetricsBuilder = new StringBuilder();
        for (Map.Entry<String, String> entry : brandSpecificMetrics.entrySet()) {
            if (brandMetricsBuilder.length() > 0) {
                brandMetricsBuilder.append(" | ");
            }
            brandMetricsBuilder.append(entry.getKey()).append("=").append(entry.getValue());
        }

        String dtcJoined = activeDtcCodes.isEmpty() ? "NONE" : String.join(";", activeDtcCodes);
        String brandJoined = brandMetricsBuilder.length() == 0 ? "NONE" : brandMetricsBuilder.toString();

        return escapeCsv(formattedTimestamp) + "," +
                escapeCsv(vehicleBrand) + "," +
                escapeCsv(engineRpm) + "," +
                escapeCsv(vehicleSpeed) + "," +
                escapeCsv(coolantTemp) + "," +
                escapeCsv(oilTemp) + "," +
                escapeCsv(brandJoined) + "," +
                escapeCsv(dtcJoined);
    }

    public String toJsonObject(int indentSpaces) {
        String indent = " ".repeat(Math.max(0, indentSpaces));
        String innerIndent = indent + "  ";
        StringBuilder json = new StringBuilder();

        json.append(indent).append("{\n");
        json.append(innerIndent).append("\"timestamp_ms\": ").append(timestampMillis).append(",\n");
        json.append(innerIndent).append("\"timestamp_iso\": \"").append(escapeJson(formattedTimestamp)).append("\",\n");
        json.append(innerIndent).append("\"vehicle_brand\": \"").append(escapeJson(vehicleBrand)).append("\",\n");
        json.append(innerIndent).append("\"standard_telemetry\": {\n");
        json.append(innerIndent).append("  \"engine_rpm\": \"").append(escapeJson(engineRpm)).append("\",\n");
        json.append(innerIndent).append("  \"vehicle_speed_kmh\": \"").append(escapeJson(vehicleSpeed)).append("\",\n");
        json.append(innerIndent).append("  \"coolant_temp_c\": \"").append(escapeJson(coolantTemp)).append("\",\n");
        json.append(innerIndent).append("  \"oil_temp_c\": \"").append(escapeJson(oilTemp)).append("\"\n");
        json.append(innerIndent).append("},\n");

        json.append(innerIndent).append("\"brand_specific_telemetry\": {");
        if (!brandSpecificMetrics.isEmpty()) {
            json.append("\n");
            int count = 0;
            for (Map.Entry<String, String> entry : brandSpecificMetrics.entrySet()) {
                json.append(innerIndent).append("  \"")
                        .append(escapeJson(entry.getKey())).append("\": \"")
                        .append(escapeJson(entry.getValue())).append("\"");
                count++;
                if (count < brandSpecificMetrics.size()) {
                    json.append(",");
                }
                json.append("\n");
            }
            json.append(innerIndent);
        }
        json.append("},\n");

        json.append(innerIndent).append("\"active_dtcs\": [");
        if (!activeDtcCodes.isEmpty()) {
            for (int i = 0; i < activeDtcCodes.size(); i++) {
                json.append("\"").append(escapeJson(activeDtcCodes.get(i))).append("\"");
                if (i < activeDtcCodes.size() - 1) {
                    json.append(", ");
                }
            }
        }
        json.append("]\n");
        json.append(indent).append("}");

        return json.toString();
    }

    private String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    private String escapeJson(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    @Override
    public String toString() {
        return "[" + formattedTimestamp + "] RPM:" + engineRpm + " | SPD:" + vehicleSpeed +
                " | CLT:" + coolantTemp + "C | OIL:" + oilTemp + "C | DTCs:" + activeDtcCodes.size();
    }
}
