package com.librediagnostic.portable.core.parser;

import java.util.Objects;

public class DtcInfo {

    private final String code;
    private final String systemCategory;
    private final String manufacturer;
    private final String description;
    private final boolean isManufacturerSpecific;

    public DtcInfo(String code, String systemCategory, String manufacturer, String description, boolean isManufacturerSpecific) {
        this.code = code != null ? code.toUpperCase() : "UNKNOWN";
        this.systemCategory = systemCategory != null ? systemCategory : "General";
        this.manufacturer = manufacturer != null ? manufacturer : "SAE Standard";
        this.description = description != null ? description : "No description available.";
        this.isManufacturerSpecific = isManufacturerSpecific;
    }

    public String getCode() {
        return code;
    }

    public String getSystemCategory() {
        return systemCategory;
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public String getDescription() {
        return description;
    }

    public boolean isManufacturerSpecific() {
        return isManufacturerSpecific;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DtcInfo dtcInfo = (DtcInfo) o;
        return Objects.equals(code, dtcInfo.code) && Objects.equals(manufacturer, dtcInfo.manufacturer);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code, manufacturer);
    }

    @Override
    public String toString() {
        return code + " [" + manufacturer + " - " + systemCategory + "]: " + description;
    }
}
