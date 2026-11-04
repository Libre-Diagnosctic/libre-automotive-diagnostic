package com.librediagnostic.portable.core.parser;

import java.util.ArrayList;
import java.util.List;

/**
 * Core algorithmic utility for parsing raw Service 03 bitstreams into standardized
 * alphanumeric Diagnostic Trouble Codes (DTCs) using standard SAE bitmasking rules.
 */
public class DtcDecoder {

    private static final char[] DTC_LETTERS = {'P', 'C', 'B', 'U'};

    /**
     * Decodes a raw alphanumeric hex string into a collection of human-readable trouble codes.
     * Maps bytes according to the standard SAE J1979 / ISO 15031-6 bit allocation matrix.
     *
     * @param rawHexPayload Cleaned response payload sequence (e.g., "010302040000")
     * @return List of formatted DTC strings (e.g., ["P0103", "C0204"])
     */
    public static List<String> decodeDtcPayload(String rawHexPayload) {
        List<String> detectedCodes = new ArrayList<>();

        if (rawHexPayload == null || rawHexPayload.trim().isEmpty() || rawHexPayload.contains("NODATA")) {
            return detectedCodes;
        }

        String clean = rawHexPayload.replaceAll("\\s+", "").toUpperCase();

        // Each distinct trouble code block consists of exactly 2 bytes (4 hex characters)
        for (int i = 0; i + 3 < clean.length(); i += 4) {
            String dtcBlock = clean.substring(i, i + 4);

            // Skip terminator padding blocks
            if ("0000".equals(dtcBlock)) {
                continue;
            }

            try {
                // Decode the high-order byte character to run mask validations
                int firstDigitHex = Integer.parseInt(dtcBlock.substring(0, 1), 16);

                // Bitmask operation: highest 2 bits of the first byte determine the system character prefix
                int systemIndex = (firstDigitHex & 0xC) >> 2;
                char prefixLetter = DTC_LETTERS[systemIndex];

                // Bitmask operation: next 2 bits identify the code type classification (0-3)
                int secondaryDigit = firstDigitHex & 0x3;

                // Structural concatenation of remaining sub-elements
                String remainingDigits = dtcBlock.substring(1, 4);
                String fullyQualifiedDtc = prefixLetter + String.valueOf(secondaryDigit) + remainingDigits;

                if (!detectedCodes.contains(fullyQualifiedDtc)) {
                    detectedCodes.add(fullyQualifiedDtc);
                }
            } catch (NumberFormatException e) {
                // Shield processing loop against internal format exceptions
            }
        }

        return detectedCodes;
    }
}
