package com.librediagnostic.portable.core.parser;

/**
 * Standard implementation of OBD-II Service 03 (Request emission-related diagnostic trouble codes).
 * Dispatches the raw sequence to fetch active fault frames from the ECU.
 */
public class ReadDtcCommand implements ObdCommand {

    private static final String DTC_COMMAND = "03";
    private static final String METRIC_NAME = "Active Trouble Codes";
    private static final String UNIT_NONE = "";

    @Override
    public String getRawCommand() {
        return DTC_COMMAND;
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
            throw new IllegalArgumentException("DTC response buffer cannot be null or empty.");
        }

        String cleanPayload = rawResponse.replaceAll("\\s+", "").toUpperCase();

        if (cleanPayload.contains("NODATA") || cleanPayload.contains("ERROR") || cleanPayload.contains("STOPPED")) {
            return "";
        }

        // Expected positive reflection signature for Service 03 is often 43 followed by DTC data
        if (cleanPayload.startsWith("43") && cleanPayload.length() >= 6) {
            return cleanPayload.substring(2);
        }

        return cleanPayload;
    }
}
