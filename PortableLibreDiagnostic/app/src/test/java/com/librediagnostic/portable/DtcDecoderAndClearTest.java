package com.librediagnostic.portable;

import org.junit.Test;
import static org.junit.Assert.*;

import com.librediagnostic.portable.core.parser.ClearDtcCommand;
import com.librediagnostic.portable.core.parser.DtcDecoder;
import com.librediagnostic.portable.core.parser.DtcDescriptionRepository;
import com.librediagnostic.portable.core.parser.DtcInfo;
import com.librediagnostic.portable.core.parser.PendingDtcCommand;
import com.librediagnostic.portable.core.parser.ResponseParser;

import java.util.List;

public class DtcDecoderAndClearTest {

    @Test
    public void testStandardAndBrandDtcBitmaskDecoding() {
        // 0300 -> P0300 (Standard), 1128 -> P1128 (VAG specific), 4035 -> C0035, 8001 -> B0001, C100 -> U0100
        String rawHexPayload = "0300112840358001C1000000";
        List<DtcInfo> decodedList = DtcDecoder.decodeDtcPayloadWithDescriptions(rawHexPayload, "VAG");

        assertEquals(5, decodedList.size());

        assertEquals("P0300", decodedList.get(0).getCode());
        assertFalse(decodedList.get(0).isManufacturerSpecific());
        assertTrue(decodedList.get(0).getDescription().contains("Misfire"));

        assertEquals("P1128", decodedList.get(1).getCode());
        assertTrue(decodedList.get(1).isManufacturerSpecific());
        assertEquals("VAG", decodedList.get(1).getManufacturer());
        assertTrue(decodedList.get(1).getDescription().contains("Fuel Trim"));

        assertEquals("C0035", decodedList.get(2).getCode());
        assertEquals("B0001", decodedList.get(3).getCode());
        assertEquals("U0100", decodedList.get(4).getCode());
    }

    @Test
    public void testDtcClearConfirmationExecution() {
        ClearDtcCommand clearCmd = new ClearDtcCommand();
        ResponseParser parser = new ResponseParser();

        assertEquals("04", clearCmd.getRawCommand());

        String positiveResult = parser.dispatchAndParse("04", "44 00 00 >");
        assertEquals("CLEARED", positiveResult);
        assertTrue(clearCmd.isClearConfirmed(positiveResult));

        String negativeResult = parser.dispatchAndParse("04", "7F 04 22 >");
        assertEquals("FAILED", negativeResult);
        assertFalse(clearCmd.isClearConfirmed(negativeResult));
    }

    @Test
    public void testPendingDtcCommandParsing() {
        PendingDtcCommand pendingCmd = new PendingDtcCommand();
        assertEquals("07", pendingCmd.getRawCommand());

        String parsedHex = pendingCmd.parseResponse("47 01 71 00 00 >");
        assertEquals("01710000", parsedHex);

        List<DtcInfo> pendingDtcs = DtcDecoder.decodeDtcPayloadWithDescriptions(parsedHex, "SAE Standard");
        assertEquals(1, pendingDtcs.size());
        assertEquals("P0171", pendingDtcs.get(0).getCode());
    }

    @Test
    public void testRepositoryCoverageCount() {
        DtcDescriptionRepository repo = new DtcDescriptionRepository();
        assertTrue(repo.getTotalSupportedCodesCount() > 120);
        assertTrue(repo.isKnownBrandCode("P2463", "VAG"));
        assertTrue(repo.isKnownBrandCode("P2A82", "BMW"));
    }
}
