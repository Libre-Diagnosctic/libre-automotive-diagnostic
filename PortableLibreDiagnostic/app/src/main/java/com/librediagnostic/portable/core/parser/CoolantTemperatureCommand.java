package com.librediagnostic.portable.core.parser;

/**
 * Technical implementation of the Standard OBD-II Service 01 PID 05 (Engine Coolant Temperature).
 * Implements the standard automotive decoding algorithm: A - 40 (in °C).
 */
public class CoolantTemperatureCommand implements ObdCommand {

    private static final String PID_COMMAND = "0105";
    private static final String METRIC_NAME = "Coolant Temperature";
    private static final String UNIT_CELSIUS = "°C";

    @Override
    public String getRawCommand() {
        return PID_COMMAND;
    }

    @Override
    public String getMetricName() {
        return METRIC_NAME;
    }

    @Override
    public String getMeasurementUnit() {
        return UNIT_CELSIUS;
    }

    @Override
    public String parseResponse(String rawResponse) throws IllegalArgumentException {
        if (rawResponse == null || rawResponse.trim().isEmpty()) {
            throw new IllegalArgumentException("Response stream buffer cannot be null or empty.");
        }

        String cleanPayload = rawResponse.replaceAll("\\s+", "").toUpperCase();

        if (cleanPayload.contains("NODATA") || cleanPayload.contains("ERROR") || cleanPayload.contains("STOPPED")) {
            return "0";
        }

        if (cleanPayload.length() >= 6 && cleanPayload.startsWith("4105")) {
            try {
                int byteA = Integer.parseInt(cleanPayload.substring(4, 6), 16);
                int calculatedTemperature = byteA - 40;
                return String.valueOf(calculatedTemperature);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Corrupted bitstream parsing signature.", e);
            }
        }

        return "0";
    }
}
