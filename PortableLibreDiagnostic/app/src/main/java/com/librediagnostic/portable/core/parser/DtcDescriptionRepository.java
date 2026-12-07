package com.librediagnostic.portable.core.parser;

import java.util.HashMap;
import java.util.Map;

public class DtcDescriptionRepository {

    private final Map<String, String> standardDescriptions;
    private final Map<String, Map<String, String>> brandSpecificDescriptions;

    public DtcDescriptionRepository() {
        this.standardDescriptions = new HashMap<>();
        this.brandSpecificDescriptions = new HashMap<>();
        initStandardPowertrainCodes();
        initStandardChassisBodyNetworkCodes();
        initBrandSpecificCodes();
    }

    private void initStandardPowertrainCodes() {
        // Fuel and Air Metering (P00xx - P02xx)
        standardDescriptions.put("P0010", "A Camshaft Position Actuator Circuit (Bank 1)");
        standardDescriptions.put("P0011", "A Camshaft Position - Timing Over-Advanced or System Performance (Bank 1)");
        standardDescriptions.put("P0012", "A Camshaft Position - Timing Over-Retarded (Bank 1)");
        standardDescriptions.put("P0016", "Crankshaft Position - Camshaft Position Correlation (Bank 1 Sensor A)");
        standardDescriptions.put("P0030", "HO2S Heater Control Circuit (Bank 1 Sensor 1)");
        standardDescriptions.put("P0036", "HO2S Heater Control Circuit (Bank 1 Sensor 2)");
        standardDescriptions.put("P0087", "Fuel Rail/System Pressure - Too Low");
        standardDescriptions.put("P0088", "Fuel Rail/System Pressure - Too High");
        standardDescriptions.put("P0089", "Fuel Pressure Regulator 1 Performance");
        standardDescriptions.put("P0100", "Mass or Volume Air Flow Circuit Malfunction");
        standardDescriptions.put("P0101", "Mass or Volume Air Flow Circuit Range/Performance Problem");
        standardDescriptions.put("P0102", "Mass or Volume Air Flow Circuit Low Input");
        standardDescriptions.put("P0103", "Mass or Volume Air Flow Circuit High Input");
        standardDescriptions.put("P0105", "Manifold Absolute Pressure/Barometric Pressure Circuit Malfunction");
        standardDescriptions.put("P0106", "Manifold Absolute Pressure/Barometric Pressure Circuit Range/Performance");
        standardDescriptions.put("P0107", "Manifold Absolute Pressure/Barometric Pressure Circuit Low Input");
        standardDescriptions.put("P0108", "Manifold Absolute Pressure/Barometric Pressure Circuit High Input");
        standardDescriptions.put("P0110", "Intake Air Temperature Circuit Malfunction");
        standardDescriptions.put("P0112", "Intake Air Temperature Circuit Low Input");
        standardDescriptions.put("P0113", "Intake Air Temperature Circuit High Input");
        standardDescriptions.put("P0115", "Engine Coolant Temperature Circuit Malfunction");
        standardDescriptions.put("P0116", "Engine Coolant Temperature Circuit Range/Performance Problem");
        standardDescriptions.put("P0117", "Engine Coolant Temperature Circuit Low Input");
        standardDescriptions.put("P0118", "Engine Coolant Temperature Circuit High Input");
        standardDescriptions.put("P0120", "Throttle/Pedal Position Sensor/Switch A Circuit Malfunction");
        standardDescriptions.put("P0121", "Throttle/Pedal Position Sensor/Switch A Circuit Range/Performance");
        standardDescriptions.put("P0122", "Throttle/Pedal Position Sensor/Switch A Circuit Low Input");
        standardDescriptions.put("P0123", "Throttle/Pedal Position Sensor/Switch A Circuit High Input");
        standardDescriptions.put("P0128", "Coolant Thermostat (Coolant Temperature Below Thermostat Regulating Temperature)");
        standardDescriptions.put("P0130", "O2 Sensor Circuit Malfunction (Bank 1 Sensor 1)");
        standardDescriptions.put("P0131", "O2 Sensor Circuit Low Voltage (Bank 1 Sensor 1)");
        standardDescriptions.put("P0132", "O2 Sensor Circuit High Voltage (Bank 1 Sensor 1)");
        standardDescriptions.put("P0133", "O2 Sensor Circuit Slow Response (Bank 1 Sensor 1)");
        standardDescriptions.put("P0134", "O2 Sensor Circuit No Activity Detected (Bank 1 Sensor 1)");
        standardDescriptions.put("P0135", "O2 Sensor Heater Circuit Malfunction (Bank 1 Sensor 1)");
        standardDescriptions.put("P0136", "O2 Sensor Circuit Malfunction (Bank 1 Sensor 2)");
        standardDescriptions.put("P0141", "O2 Sensor Heater Circuit Malfunction (Bank 1 Sensor 2)");
        standardDescriptions.put("P0171", "System Too Lean (Bank 1)");
        standardDescriptions.put("P0172", "System Too Rich (Bank 1)");
        standardDescriptions.put("P0174", "System Too Lean (Bank 2)");
        standardDescriptions.put("P0175", "System Too Rich (Bank 2)");
        standardDescriptions.put("P0190", "Fuel Rail Pressure Sensor Circuit Malfunction");
        standardDescriptions.put("P0191", "Fuel Rail Pressure Sensor Circuit Range/Performance");
        standardDescriptions.put("P0200", "Injector Circuit Malfunction");
        standardDescriptions.put("P0201", "Cylinder 1 Injector Circuit Malfunction");
        standardDescriptions.put("P0202", "Cylinder 2 Injector Circuit Malfunction");
        standardDescriptions.put("P0203", "Cylinder 3 Injector Circuit Malfunction");
        standardDescriptions.put("P0204", "Cylinder 4 Injector Circuit Malfunction");
        standardDescriptions.put("P0205", "Cylinder 5 Injector Circuit Malfunction");
        standardDescriptions.put("P0206", "Cylinder 6 Injector Circuit Malfunction");
        standardDescriptions.put("P0217", "Engine Overtemp Condition");
        standardDescriptions.put("P0234", "Engine Overboost Condition");
        standardDescriptions.put("P0236", "Turbocharger Boost Sensor A Circuit Range/Performance");
        standardDescriptions.put("P0237", "Turbocharger Boost Sensor A Circuit Low");
        standardDescriptions.put("P0238", "Turbocharger Boost Sensor A Circuit High");
        standardDescriptions.put("P0299", "Turbocharger/Supercharger A Underboost Condition");

        // Ignition System & Misfire (P03xx)
        standardDescriptions.put("P0300", "Random/Multiple Cylinder Misfire Detected");
        standardDescriptions.put("P0301", "Cylinder 1 Misfire Detected");
        standardDescriptions.put("P0302", "Cylinder 2 Misfire Detected");
        standardDescriptions.put("P0303", "Cylinder 3 Misfire Detected");
        standardDescriptions.put("P0304", "Cylinder 4 Misfire Detected");
        standardDescriptions.put("P0305", "Cylinder 5 Misfire Detected");
        standardDescriptions.put("P0306", "Cylinder 6 Misfire Detected");
        standardDescriptions.put("P0325", "Knock Sensor 1 Circuit Malfunction (Bank 1)");
        standardDescriptions.put("P0335", "Crankshaft Position Sensor A Circuit Malfunction");
        standardDescriptions.put("P0336", "Crankshaft Position Sensor A Circuit Range/Performance");
        standardDescriptions.put("P0340", "Camshaft Position Sensor A Circuit Malfunction (Bank 1)");
        standardDescriptions.put("P0341", "Camshaft Position Sensor A Circuit Range/Performance (Bank 1)");
        standardDescriptions.put("P0351", "Ignition Coil A Primary/Secondary Circuit Malfunction");
        standardDescriptions.put("P0352", "Ignition Coil B Primary/Secondary Circuit Malfunction");
        standardDescriptions.put("P0380", "Glow Plug/Heater Circuit A Malfunction");

        // Auxiliary Emission Controls (P04xx)
        standardDescriptions.put("P0400", "Exhaust Gas Recirculation Flow Malfunction");
        standardDescriptions.put("P0401", "Exhaust Gas Recirculation Flow Insufficient Detected");
        standardDescriptions.put("P0402", "Exhaust Gas Recirculation Flow Excessive Detected");
        standardDescriptions.put("P0403", "Exhaust Gas Recirculation Control Circuit");
        standardDescriptions.put("P0420", "Catalyst System Efficiency Below Threshold (Bank 1)");
        standardDescriptions.put("P0430", "Catalyst System Efficiency Below Threshold (Bank 2)");
        standardDescriptions.put("P0440", "Evaporative Emission Control System Malfunction");
        standardDescriptions.put("P0441", "Evaporative Emission Control System Incorrect Purge Flow");
        standardDescriptions.put("P0442", "Evaporative Emission Control System Leak Detected (Small Leak)");
        standardDescriptions.put("P0443", "Evaporative Emission Control System Purge Control Valve Circuit");
        standardDescriptions.put("P0455", "Evaporative Emission Control System Leak Detected (Gross Leak)");
        standardDescriptions.put("P0480", "Cooling Fan 1 Control Circuit Malfunction");

        // Vehicle Speed, Idle & Transmission (P05xx - P07xx)
        standardDescriptions.put("P0500", "Vehicle Speed Sensor Malfunction");
        standardDescriptions.put("P0505", "Idle Control System Malfunction");
        standardDescriptions.put("P0506", "Idle Control System RPM Lower Than Expected");
        standardDescriptions.put("P0507", "Idle Control System RPM Higher Than Expected");
        standardDescriptions.put("P0562", "System Voltage Low");
        standardDescriptions.put("P0563", "System Voltage High");
        standardDescriptions.put("P0600", "Serial Communication Link Malfunction");
        standardDescriptions.put("P0606", "ECM/PCM Processor Fault");
        standardDescriptions.put("P0700", "Transmission Control System Malfunction");
        standardDescriptions.put("P0715", "Input/Turbine Speed Sensor Circuit Malfunction");
        standardDescriptions.put("P0720", "Output Speed Sensor Circuit Malfunction");
        standardDescriptions.put("P0730", "Incorrect Gear Ratio");
        standardDescriptions.put("P0740", "Torque Converter Clutch Circuit Malfunction");
        standardDescriptions.put("P2002", "Particulate Trap Efficiency Below Threshold (Bank 1)");
        standardDescriptions.put("P2187", "System Too Lean at Idle (Bank 1)");
        standardDescriptions.put("P2279", "Intake Air System Leak");
    }

    private void initStandardChassisBodyNetworkCodes() {
        // Chassis (C0xxx)
        standardDescriptions.put("C0031", "Left Front Wheel Speed Sensor Circuit");
        standardDescriptions.put("C0034", "Right Front Wheel Speed Sensor Circuit");
        standardDescriptions.put("C0035", "Left Front Wheel Speed Sensor Circuit Malfunction");
        standardDescriptions.put("C0037", "Left Rear Wheel Speed Sensor Circuit");
        standardDescriptions.put("C003A", "Right Rear Wheel Speed Sensor Circuit");
        standardDescriptions.put("C0040", "Right Front Wheel Speed Sensor Circuit Malfunction");
        standardDescriptions.put("C0051", "Steering Wheel Position Sensor");
        standardDescriptions.put("C0265", "EBCM Motor Relay Circuit");
        standardDescriptions.put("C0550", "Electronic Control Unit (ECU) Performance");
// Body (B0xxx)
        standardDescriptions.put("B0001", "Driver Frontal Stage 1 Deployment Control");
        standardDescriptions.put("B0002", "Driver Frontal Stage 2 Deployment Control");
        standardDescriptions.put("B0010", "Passenger Frontal Stage 1 Deployment Control");
        standardDescriptions.put("B0020", "Left Side Airbag Deployment Control");
        standardDescriptions.put("B0028", "Right Side Airbag Deployment Control");
        standardDescriptions.put("B0100", "Electronic Frontal Sensor 1 Malfunction");
        standardDescriptions.put("B1000", "ECU Malfunction (Body Control Module)");
// Network (U0xxx)
        standardDescriptions.put("U0001", "High Speed CAN Communication Bus");
        standardDescriptions.put("U0002", "High Speed CAN Communication Bus Performance");
        standardDescriptions.put("U0073", "Control Module Communication Bus Off");
        standardDescriptions.put("U0100", "Lost Communication With ECM/PCM A");
        standardDescriptions.put("U0101", "Lost Communication With TCM");
        standardDescriptions.put("U0121", "Lost Communication With Anti-Lock Brake System (ABS) Control Module");
        standardDescriptions.put("U0140", "Lost Communication With Body Control Module");
        standardDescriptions.put("U0155", "Lost Communication With Instrument Panel Cluster (IPC) Control Module");
        standardDescriptions.put("U0401", "Invalid Data Received From ECM/PCM A");
    }
    private void initBrandSpecificCodes() {
// VAG (VW / Audi / Skoda / Seat)
        Map<String, String> vagCodes = new HashMap<>();
        vagCodes.put("P1128", "Fuel Trim; Bank 1 (Mult): System too Lean");
        vagCodes.put("P1136", "Fuel Trim; Bank 1 (Add): System too Lean");
        vagCodes.put("P1296", "Cooling System Malfunction (Thermostat / Coolant Temp Sensor)");
        vagCodes.put("P1335", "Engine Torque Monitor 2: Control Limit Exceeded");
        vagCodes.put("P1545", "Throttle Valve Controller: Malfunction");
        vagCodes.put("P1570", "Engine Control Module (ECM) Disabled (Immobilizer)");
        vagCodes.put("P1602", "Power Supply Terminal 30: Voltage too Low");
        vagCodes.put("P1648", "CAN-Bus System: Defective");
        vagCodes.put("P1857", "Load Signal: Error Message from ECU");
        vagCodes.put("P2015", "Intake Manifold Runner Position Sensor/Switch Circuit Range/Performance");
        vagCodes.put("P2463", "Diesel Particulate Filter Restriction - Soot Accumulation (VAG DPF)");
        brandSpecificDescriptions.put("VAG", vagCodes);
// BMW
        Map<String, String> bmwCodes = new HashMap<>();
        bmwCodes.put("P1083", "Fuel Control Mixture Lean (Bank 1 Sensor 1)");
        bmwCodes.put("P1085", "Fuel Control Mixture Lean (Bank 2 Sensor 1)");
        bmwCodes.put("P1159", "Fuel Trim Additive Per Ignition Bank 2 High");
        bmwCodes.put("P1345", "Misfire Cylinder 2 With Fuel Cut-off");
        bmwCodes.put("P1415", "Secondary Air Injection System Bank 1");
        bmwCodes.put("P1515", "Idle Speed Control Valve Mechanical Fault");
        bmwCodes.put("P1620", "Map Cooling Thermostat Control Circuit High");
        bmwCodes.put("P1747", "CAN Bus Monitoring / EGS Signal Error");
        bmwCodes.put("P2A82", "VANOS Intake Solenoid Valve Mechanical Jam");
        bmwCodes.put("P2A87", "Exhaust VANOS Mechanism Mechanical Fault");
        brandSpecificDescriptions.put("BMW", bmwCodes);
// Mercedes-Benz
        Map<String, String> mercedesCodes = new HashMap<>();
        mercedesCodes.put("P1176", "O2 Sensor Heater Circuit Bank 1 Sensor 2");
        mercedesCodes.put("P1222", "Accelerator Pedal Position Sensor 1 Signal Voltage");
        mercedesCodes.put("P1453", "Secondary Air Injection Pump Relay Circuit");
        mercedesCodes.put("P1570", "Drive Authorization System (DAS) / Immobilizer Fault");
        mercedesCodes.put("P1876", "Wheel Speed Signals from ESP Control Module Not Available");
        mercedesCodes.put("P2004", "Intake Manifold Runner Control Stuck Open Bank 1");
        mercedesCodes.put("P2510", "ECM/PCM Power Relay Sense Circuit Range/Performance");
        brandSpecificDescriptions.put("MERCEDES", mercedesCodes);
// Ford
        Map<String, String> fordCodes = new HashMap<>();
        fordCodes.put("P1000", "OBD Systems Readiness Test Not Complete");
        fordCodes.put("P1131", "Lack of Upstream Heated Oxygen Sensor Switch - Sensor Indicates Lean");
        fordCodes.put("P1260", "Theft Detected, Vehicle Immobilized");
        fordCodes.put("P1401", "DPFE Sensor Circuit High Voltage Detected");
        fordCodes.put("P1504", "Idle Air Control Circuit Malfunction");
        fordCodes.put("P1632", "Smart Alternator Faults Sensor/Circuit Malfunction");
        fordCodes.put("P2291", "Injector Control Pressure Too Low - Engine Cranking");
        brandSpecificDescriptions.put("FORD", fordCodes);
// PSA (Peugeot / Citroen)
        Map<String, String> psaCodes = new HashMap<>();
        psaCodes.put("P1113", "Fuel Rail Pressure Sensor Signal - Pressure Below Minimum");
        psaCodes.put("P1351", "IDM Input Circuit Malfunction / Glow Plug Relay Control Circuit");
        psaCodes.put("P1445", "Additive Adding System: Quantity of Additive Too High (FAP Filter)");
        psaCodes.put("P1598", "Cooling Circuit Bypass Solenoid Valve Control Fault");
        psaCodes.put("P1693", "Controlled Engine Start/Stop Fault");
        psaCodes.put("P2562", "Turbocharger Boost Control Position Sensor A Circuit");
        brandSpecificDescriptions.put("PSA", psaCodes);
// Toyota / Lexus
        Map<String, String> toyotaCodes = new HashMap<>();
        toyotaCodes.put("P1135", "Air/Fuel Ratio Sensor Heater Circuit Response Malfunction (Bank 1 Sensor 1)");
        toyotaCodes.put("P1300", "Igniter Circuit Malfunction No. 1");
        toyotaCodes.put("P1349", "VVT System Malfunction (Bank 1)");
        toyotaCodes.put("P1604", "Startability Malfunction");
        toyotaCodes.put("P1605", "Rough Idling");
        brandSpecificDescriptions.put("TOYOTA", toyotaCodes);
// Opel / Vauxhall
        Map<String, String> opelCodes = new HashMap<>();
        opelCodes.put("P1105", "Barometric Pressure Sensor Circuit");
        opelCodes.put("P1125", "Critical System Malfunction / Boost Pressure Solenoid");
        opelCodes.put("P1405", "Exhaust Gas Recirculation (EGR) Valve Position Sensor");
        opelCodes.put("P1555", "Throttle Position Sensor (TPS) Load Signal Not Plausible");
        opelCodes.put("P1614", "Wrong Transponder Key / Immobilizer Fault");
        brandSpecificDescriptions.put("OPEL", opelCodes);
    }
    public String getDescription(String dtcCode, String brand) {
        if (dtcCode == null || dtcCode.trim().isEmpty()) {
            return "Invalid Diagnostic Trouble Code";
        }
        String normalizedCode = dtcCode.trim().toUpperCase();
        String normalizedBrand = brand != null ? brand.trim().toUpperCase() : "";
        if (!normalizedBrand.isEmpty() && brandSpecificDescriptions.containsKey(normalizedBrand)) {
            Map<String, String> brandMap = brandSpecificDescriptions.get(normalizedBrand);
            if (brandMap != null && brandMap.containsKey(normalizedCode)) {
                return brandMap.get(normalizedCode);
            }
        }
        for (Map.Entry<String, Map<String, String>> entry : brandSpecificDescriptions.entrySet()) {
            if (entry.getValue().containsKey(normalizedCode)) {
                return "[" + entry.getKey() + "] " + entry.getValue().get(normalizedCode);
            }
        }
        if (standardDescriptions.containsKey(normalizedCode)) {
            return standardDescriptions.get(normalizedCode);
        }
        return "Manufacturer-Specific or Unregistered Fault Code (" + normalizedCode + ")";
    }
    public boolean isKnownBrandCode(String dtcCode, String brand) {
        if (dtcCode == null || brand == null) {
            return false;
        }
        Map<String, String> brandMap = brandSpecificDescriptions.get(brand.trim().toUpperCase());
        return brandMap != null && brandMap.containsKey(dtcCode.trim().toUpperCase());
    }
    public int getTotalSupportedCodesCount() {
        int total = standardDescriptions.size();
        for (Map<String, String> map : brandSpecificDescriptions.values()) {
            total += map.size();
        }
        return total;
    }
}