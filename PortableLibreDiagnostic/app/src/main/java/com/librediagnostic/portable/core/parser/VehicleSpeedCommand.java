package com.librediagnostic.portable.core.parser;


/**
 * Technical implementation of the Standard OBD-II Service 01 PID 0D (Vehicle Speed).
 * Implements the standard automotive decoding algorithm: A (directly in km/h).
 */
public class VehicleSpeedCommand implements ObdCommand {

    private static final String PID_COMMAND = "010D";
    private static final String METRIC_NAME = "Vehicle Speed";
    private static final String UNIT_KMH = "km/h";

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
        return UNIT_KMH;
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

        if (cleanPayload.length() >= 6 && cleanPayload.startsWith("410D")) {
            try {
                int byteA = Integer.parseInt(cleanPayload.substring(4, 6), 16);
                return String.valueOf(byteA);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Corrupted bitstream parsing signature.", e);
            }
        }

        return "0";
    }
}
