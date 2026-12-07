package com.librediagnostic.portable.core.parser;

import java.util.ArrayList;
import java.util.List;

public class DtcDecoder {

    private static final char[] DTC_LETTERS = {'P', 'C', 'B', 'U'};
    private static final String[] SYSTEM_NAMES = {
            "Powertrain (Engine & Transmission)",
            "Chassis (ABS, Steering & Suspension)",
            "Body (Interior, Airbags & Climate)",
            "Network (CAN Bus & Inter-ECU Links)"
    };

    private static final DtcDescriptionRepository descriptionRepository = new DtcDescriptionRepository();

    public static List<DtcInfo> decodeDtcPayloadWithDescriptions(String rawHexPayload, String brand) {
        List<DtcInfo> detectedDtcs = new ArrayList<>();

        if (rawHexPayload == null || rawHexPayload.trim().isEmpty() || rawHexPayload.contains("NODATA")) {
            return detectedDtcs;
        }

        String clean = rawHexPayload.replaceAll("\\s+", "").toUpperCase();
        String targetBrand = (brand == null || brand.trim().isEmpty()) ? "SAE Standard" : brand.trim().toUpperCase();

        for (int i = 0; i + 3 < clean.length(); i += 4) {
            String dtcBlock = clean.substring(i, i + 4);

            if ("0000".equals(dtcBlock)) {
                continue;
            }

            try {
                int firstDigitHex = Integer.parseInt(dtcBlock.substring(0, 1), 16);

                int systemIndex = (firstDigitHex & 0xC) >> 2;
                char prefixLetter = DTC_LETTERS[systemIndex];
                String systemCategory = SYSTEM_NAMES[systemIndex];

                int secondaryDigit = firstDigitHex & 0x3;
                boolean isManufacturerSpecific = (secondaryDigit == 1 || secondaryDigit == 3);

                String remainingDigits = dtcBlock.substring(1, 4);
                String fullyQualifiedCode = prefixLetter + String.valueOf(secondaryDigit) + remainingDigits;

                String description = descriptionRepository.getDescription(fullyQualifiedCode, targetBrand);
                String resolvedManufacturer = isManufacturerSpecific ? targetBrand : "SAE J1979 Standard";

                DtcInfo dtcInfo = new DtcInfo(
                        fullyQualifiedCode,
                        systemCategory,
                        resolvedManufacturer,
                        description,
                        isManufacturerSpecific
                );

                if (!detectedDtcs.contains(dtcInfo)) {
                    detectedDtcs.add(dtcInfo);
                }
            } catch (NumberFormatException ignored) {
            }
        }

        return detectedDtcs;
    }

    public static List<String> decodeDtcPayload(String rawHexPayload) {
        List<DtcInfo> infoList = decodeDtcPayloadWithDescriptions(rawHexPayload, null);
        List<String> legacyCodes = new ArrayList<>();
        for (DtcInfo info : infoList) {
            legacyCodes.add(info.getCode());
        }
        return legacyCodes;
    }
}
