package com.librediagnostic.portable.core.parser;

/**
 * Dynamic implementation for Brand-Specific and Manufacturer-Defined PIDs/DIDs.
 * Supports UDS Mode 22 (Read Data By Identifier) with custom CAN routing headers.
 */
public class BrandSpecificCommand implements ObdCommand {

    private final String customHeader;
    private final String modeAndPid;
    private final String metricName;
    private final String unit;

    /**
     * Instantiates a manufacturer-specific instruction payload block.
     *
     * @param customHeader Target CAN ID or routing configuration (e.g., "7E0")
     * @param modeAndPid   Combined UDS mode and identifier bytes (e.g., "221A04")
     * @param metricName   Descriptive tracking profile string
     * @param unit         Measurement scale representation
     */
    public BrandSpecificCommand(String customHeader, String modeAndPid, String metricName, String unit) {
        this.customHeader = customHeader;
        this.modeAndPid = modeAndPid != null ? modeAndPid.replaceAll("\\s+", "").toUpperCase() : "220000";
        this.metricName = metricName != null ? metricName : "Specific Parameter";
        this.unit = unit != null ? unit : "";
    }

    public String getCustomHeader() {
        return customHeader;
    }

    @Override
    public String getRawCommand() {
        return modeAndPid;
    }

    @Override
    public String getMetricName() {
        return metricName;
    }

    @Override
    public String getMeasurementUnit() {
        return unit;
    }

    @Override
    public String parseResponse(String rawResponse) throws IllegalArgumentException {
        if (rawResponse == null || rawResponse.trim().isEmpty()) {
            throw new IllegalArgumentException("Hardware bitstream buffer is invalid.");
        }

        String clean = rawResponse.replaceAll("\\s+", "").toUpperCase();

        if (clean.contains("NODATA") || clean.contains("ERROR")) {
            return "0";
        }

        // Positive reflection check for UDS Mode 22 -> Returns 62 + PID bytes
        String expectedPrefix = "62" + modeAndPid.substring(2);
        if (clean.contains(expectedPrefix)) {
            try {
                int index = clean.indexOf(expectedPrefix) + expectedPrefix.length();
                if (clean.length() >= index + 2) {
                    // Extract payload resolution bytes for analysis
                    int dynamicValue = Integer.parseInt(clean.substring(index, index + 2), 16);
                    return String.valueOf(dynamicValue);
                }
            } catch (Exception e) {
                throw new IllegalArgumentException("Extended manufacturer frame failure.", e);
            }
        }

        return "0";
    }
}
