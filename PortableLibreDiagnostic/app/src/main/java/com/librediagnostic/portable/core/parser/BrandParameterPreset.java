package com.librediagnostic.portable.core.parser;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class BrandParameterPreset {

    public static class ParameterDefinition {
        private final String brand;
        private final String canHeader;
        private final boolean is29Bit;
        private final String udsCommand;
        private final String displayName;
        private final String unit;
        private final double scaleFactor;
        private final double offset;

        public ParameterDefinition(
                String brand,
                String canHeader,
                boolean is29Bit,
                String udsCommand,
                String displayName,
                String unit,
                double scaleFactor,
                double offset
        ) {
            this.brand = brand;
            this.canHeader = canHeader;
            this.is29Bit = is29Bit;
            this.udsCommand = udsCommand;
            this.displayName = displayName;
            this.unit = unit;
            this.scaleFactor = scaleFactor;
            this.offset = offset;
        }

        public String getBrand() { return brand; }
        public String getCanHeader() { return canHeader; }
        public boolean is29Bit() { return is29Bit; }
        public String getUdsCommand() { return udsCommand; }
        public String getDisplayName() { return displayName; }
        public String getUnit() { return unit; }
        public double getScaleFactor() { return scaleFactor; }
        public double getOffset() { return offset; }

        public BrandSpecificCommand toExecutableCommand() {
            return new BrandSpecificCommand(canHeader, udsCommand, displayName, unit);
        }

        @Override
        public String toString() {
            return "[" + brand + "] " + displayName + " (" + udsCommand + ")";
        }
    }

    private static final Map<String, List<ParameterDefinition>> PRESET_CATALOG = new LinkedHashMap<>();

    static {
        // VAG (VW / Audi / Skoda / Seat)
        List<ParameterDefinition> vagParams = new ArrayList<>();
        vagParams.add(new ParameterDefinition("VAG", "7E0", false, "221A04", "DPF Soot Mass Calculated", "g", 0.01, 0.0));
        vagParams.add(new ParameterDefinition("VAG", "7E0", false, "221156", "Turbocharger Actual Boost Pressure", "mbar", 10.0, 0.0));
        vagParams.add(new ParameterDefinition("VAG", "7E0", false, "2216A9", "Injector 1 Deviation Quantity", "mg/str", 0.01, -5.0));
        vagParams.add(new ParameterDefinition("VAG", "7E1", false, "221E2C", "DSG Transmission Clutch Oil Temp", "°C", 1.0, -40.0));
        PRESET_CATALOG.put("VAG", Collections.unmodifiableList(vagParams));

        // BMW
        List<ParameterDefinition> bmwParams = new ArrayList<>();
        bmwParams.add(new ParameterDefinition("BMW", "18DA10F1", true, "224807", "DPF Ash Accumulation Mass", "g", 0.1, 0.0));
        bmwParams.add(new ParameterDefinition("BMW", "18DA10F1", true, "22581D", "Rail Pressure Actual", "bar", 10.0, 0.0));
        bmwParams.add(new ParameterDefinition("BMW", "18DA10F1", true, "224602", "VANOS Intake Camshaft Angle", "°CA", 0.5, -64.0));
        bmwParams.add(new ParameterDefinition("BMW", "18DA18F1", true, "222014", "ZF 8HP Gearbox Sump Temp", "°C", 1.0, -40.0));
        PRESET_CATALOG.put("BMW", Collections.unmodifiableList(bmwParams));

        // Mercedes-Benz
        List<ParameterDefinition> mercedesParams = new ArrayList<>();
        mercedesParams.add(new ParameterDefinition("MERCEDES", "7E0", false, "22010C", "DPF Differential Pressure", "hPa", 1.0, 0.0));
        mercedesParams.add(new ParameterDefinition("MERCEDES", "7E0", false, "220142", "Boost Pressure Actuator Position", "%", 0.392, 0.0));
        mercedesParams.add(new ParameterDefinition("MERCEDES", "7E1", false, "220210", "7G-Tronic Transmission Fluid Temp", "°C", 1.0, -40.0));
        PRESET_CATALOG.put("MERCEDES", Collections.unmodifiableList(mercedesParams));

        // Ford
        List<ParameterDefinition> fordParams = new ArrayList<>();
        fordParams.add(new ParameterDefinition("FORD", "7E0", false, "2203B3", "Cylinder Head Temperature (CHT)", "°C", 1.0, -40.0));
        fordParams.add(new ParameterDefinition("FORD", "7E0", false, "22042B", "DPF Soot Load Percentage", "%", 0.5, 0.0));
        fordParams.add(new ParameterDefinition("FORD", "7E1", false, "221E1C", "PowerShift Transmission Fluid Temp", "°C", 1.0, -40.0));
        PRESET_CATALOG.put("FORD", Collections.unmodifiableList(fordParams));

        // PSA (Peugeot / Citroen)
        List<ParameterDefinition> psaParams = new ArrayList<>();
        psaParams.add(new ParameterDefinition("PSA", "7E0", false, "22D40A", "FAP Additive Eolys Remaining", "mL", 10.0, 0.0));
        psaParams.add(new ParameterDefinition("PSA", "7E0", false, "22D412", "Average Distance Between Regens", "km", 10.0, 0.0));
        psaParams.add(new ParameterDefinition("PSA", "7E0", false, "22D105", "Turbo Variable Geometry Solenoid", "%", 0.392, 0.0));
        PRESET_CATALOG.put("PSA", Collections.unmodifiableList(psaParams));
    }

    public static List<String> getSupportedBrands() {
        List<String> brands = new ArrayList<>();
        brands.add("SAE STANDARD");
        brands.addAll(PRESET_CATALOG.keySet());
        return brands;
    }

    public static List<ParameterDefinition> getParametersForBrand(String brand) {
        if (brand == null || brand.trim().isEmpty()) {
            return Collections.emptyList();
        }
        List<ParameterDefinition> list = PRESET_CATALOG.get(brand.trim().toUpperCase());
        return list != null ? list : Collections.emptyList();
    }
}
