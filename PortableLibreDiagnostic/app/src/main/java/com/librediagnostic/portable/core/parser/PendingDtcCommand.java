package com.librediagnostic.portable.core.parser;

public class PendingDtcCommand implements ObdCommand {

    private static final String PENDING_DTC_COMMAND = "07";
    private static final String METRIC_NAME = "Pending Diagnostic Trouble Codes";
    private static final String UNIT_NONE = "";
    private static final String POSITIVE_RESPONSE_PREFIX = "47";

    @Override
    public String getRawCommand() {
        return PENDING_DTC_COMMAND;
    }

    @Override
    public String getMetricName() {
        return METRIC_NAME;
    }

    @Override
    public String getMeasurementUnit() {
        return UNIT_NONE;
    }

    @Override
    public String parseResponse(String rawResponse) throws IllegalArgumentException {
        if (rawResponse == null || rawResponse.trim().isEmpty()) {
            throw new IllegalArgumentException("Pending DTC response buffer cannot be null or empty.");
        }

        String cleanPayload = rawResponse.replaceAll("\\s+", "")
                .replaceAll(">+", "")
                .replaceAll("\\r", "")
                .replaceAll("\\n", "")
                .toUpperCase();

        if (cleanPayload.contains("NODATA") || cleanPayload.contains("ERROR") || cleanPayload.contains("STOPPED")) {
            return "";
        }

        if (cleanPayload.contains(POSITIVE_RESPONSE_PREFIX)) {
            int prefixIndex = cleanPayload.indexOf(POSITIVE_RESPONSE_PREFIX);
            if (cleanPayload.length() >= prefixIndex + 6) {
                return cleanPayload.substring(prefixIndex + 2);
            }
        }

        return "";
    }
}