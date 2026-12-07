package com.librediagnostic.portable.core.parser;

public class ClearDtcCommand implements ObdCommand {

    private static final String CLEAR_COMMAND = "04";
    private static final String METRIC_NAME = "Clear Diagnostic Trouble Codes";
    private static final String UNIT_NONE = "";
    private static final String POSITIVE_RESPONSE_PREFIX = "44";

    @Override
    public String getRawCommand() {
        return CLEAR_COMMAND;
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
            throw new IllegalArgumentException("Empty response received during DTC clear execution.");
        }

        String cleanPayload = rawResponse.replaceAll("\\s+", "")
                .replaceAll(">+", "")
                .replaceAll("\\r", "")
                .replaceAll("\\n", "")
                .toUpperCase();

        if (cleanPayload.contains("NODATA") || cleanPayload.contains("ERROR") || cleanPayload.contains("STOPPED")) {
            return "FAILED";
        }

        if (cleanPayload.startsWith(POSITIVE_RESPONSE_PREFIX) || cleanPayload.contains(POSITIVE_RESPONSE_PREFIX)) {
            return "CLEARED";
        }

        return "UNKNOWN_STATE";
    }

    public boolean isClearConfirmed(String parsedStatus) {
        return "CLEARED".equals(parsedStatus);
    }
}
