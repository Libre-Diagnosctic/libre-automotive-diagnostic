package com.librediagnostic.portable.core.parser;

import java.util.HashMap;
import java.util.Map;

public class ResponseParser {

    private final Map<String, ObdCommand> commandRegistry;

    public ResponseParser() {
        this.commandRegistry = new HashMap<>();
        registerDefaultCommands();
    }

    private void registerDefaultCommands() {
        ObdCommand rpm = new EngineRpmCommand();
        commandRegistry.put(rpm.getRawCommand(), rpm);

        ObdCommand speed = new VehicleSpeedCommand();
        commandRegistry.put(speed.getRawCommand(), speed);

        ObdCommand coolant = new CoolantTemperatureCommand();
        commandRegistry.put(coolant.getRawCommand(), coolant);

        ObdCommand engineOil = new EngineTemperatureCommand();
        commandRegistry.put(engineOil.getRawCommand(), engineOil);

        ObdCommand dtcReader = new ReadDtcCommand();
        commandRegistry.put(dtcReader.getRawCommand(), dtcReader);

        ObdCommand dtcClearer = new ClearDtcCommand();
        commandRegistry.put(dtcClearer.getRawCommand(), dtcClearer);
    }

    public void registerDynamicCommand(ObdCommand customCommand) {
        if (customCommand != null && customCommand.getRawCommand() != null) {
            commandRegistry.put(customCommand.getRawCommand().toUpperCase(), customCommand);
        }
    }

    public String sanitize(String rawInput) {
        if (rawInput == null) {
            return "";
        }
        return rawInput.replaceAll("\\s+", "")
                .replaceAll(">+", "")
                .replaceAll("\\r", "")
                .replaceAll("\\n", "")
                .toUpperCase();
    }

    public boolean isErrorFrame(String sanitizedPayload) {
        if (sanitizedPayload == null || sanitizedPayload.isEmpty()) {
            return true;
        }
        return sanitizedPayload.contains("NODATA") ||
                sanitizedPayload.contains("ERROR") ||
                sanitizedPayload.contains("STOPPED") ||
                sanitizedPayload.contains("UNABLETOCONNECT") ||
                sanitizedPayload.contains("BUSINITERROR") ||
                sanitizedPayload.startsWith("7F");
    }

    public String stripCanHeader(String sanitizedPayload, boolean isExtended29Bit) {
        if (sanitizedPayload == null) {
            return "";
        }
        int headerLength = isExtended29Bit ? 8 : 3;
        if (sanitizedPayload.length() > headerLength + 2) {
            String potentialBody = sanitizedPayload.substring(headerLength);
            if (potentialBody.startsWith("41") || potentialBody.startsWith("43") ||
                    potentialBody.startsWith("44") || potentialBody.startsWith("62")) {
                return potentialBody;
            }
            if (potentialBody.length() > 2) {
                String bodyWithPci = potentialBody.substring(2);
                if (bodyWithPci.startsWith("41") || bodyWithPci.startsWith("43") ||
                        bodyWithPci.startsWith("44") || bodyWithPci.startsWith("62")) {
                    return bodyWithPci;
                }
            }
        }
        return sanitizedPayload;
    }

    public String dispatchAndParse(String commandId, String rawResponse) {
        String cleanPayload = sanitize(rawResponse);

        if (isErrorFrame(cleanPayload)) {
            if ("04".equals(commandId)) {
                return "FAILED";
            }
            return "0";
        }

        ObdCommand targetCommand = commandRegistry.get(commandId);
        if (targetCommand != null) {
            try {
                return targetCommand.parseResponse(cleanPayload);
            } catch (IllegalArgumentException e) {
                return "04".equals(commandId) ? "FAILED" : "0";
            }
        }
        return "0";
    }
}
