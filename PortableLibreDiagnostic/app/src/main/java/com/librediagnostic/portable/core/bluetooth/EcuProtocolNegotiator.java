package com.librediagnostic.portable.core.bluetooth;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

public class EcuProtocolNegotiator {

    private final BluetoothManager bluetoothManager;
    private String negotiatedProtocolCode = "0";
    private String negotiatedProtocolDescription = "Auto";

    private static final Map<String, String> SUPPORTED_PROTOCOLS = new LinkedHashMap<>();

    static {
        SUPPORTED_PROTOCOLS.put("6", "ISO 15765-4 CAN (11 bit ID, 500 kbaud)");
        SUPPORTED_PROTOCOLS.put("7", "ISO 15765-4 CAN (29 bit ID, 500 kbaud)");
        SUPPORTED_PROTOCOLS.put("8", "ISO 15765-4 CAN (11 bit ID, 250 kbaud)");
        SUPPORTED_PROTOCOLS.put("9", "ISO 15765-4 CAN (29 bit ID, 250 kbaud)");
        SUPPORTED_PROTOCOLS.put("3", "ISO 9141-2 (5 baud init, 10.4 kbaud)");
        SUPPORTED_PROTOCOLS.put("4", "ISO 14230-4 KWP (5 baud init, 10.4 kbaud)");
        SUPPORTED_PROTOCOLS.put("5", "ISO 14230-4 KWP (fast init, 10.4 kbaud)");
    }

    public EcuProtocolNegotiator(BluetoothManager bluetoothManager) {
        this.bluetoothManager = bluetoothManager;
    }

    public synchronized boolean negotiateOptimalProtocol() throws IOException {
        if (!bluetoothManager.isConnected()) {
            throw new IOException("Cannot negotiate protocol: Bluetooth link inactive.");
        }

        // Base adapter reset and optimization
        sendAtCommand("AT Z", 1000);
        sendAtCommand("AT E0", 300);
        sendAtCommand("AT L0", 300);
        sendAtCommand("AT S0", 300);
        sendAtCommand("AT H1", 300);
        sendAtCommand("AT AT1", 300);

        // Attempt fast auto-negotiation first
        sendAtCommand("AT SP 0", 300);
        String autoProbe = sendAtCommand("0100", 1500);
        if (isValidEcuHandshake(autoProbe)) {
            String detectedNum = sendAtCommand("AT DPN", 300).replace("A", "");
            negotiatedProtocolCode = detectedNum;
            negotiatedProtocolDescription = sendAtCommand("AT DP", 300);
            return true;
        }

        // Sequential fallback probing across explicit protocols
        for (Map.Entry<String, String> protocol : SUPPORTED_PROTOCOLS.entrySet()) {
            String code = protocol.getKey();
            sendAtCommand("AT SP " + code, 300);
            String probeResponse = sendAtCommand("0100", 1200);

            if (isValidEcuHandshake(probeResponse)) {
                negotiatedProtocolCode = code;
                negotiatedProtocolDescription = protocol.getValue();
                return true;
            }
        }

        return false;
    }

    private boolean isValidEcuHandshake(String response) {
        if (response == null || response.isEmpty()) {
            return false;
        }
        return response.contains("4100") &&
                !response.contains("UNABLETOCONNECT") &&
                !response.contains("BUSINITERROR") &&
                !response.contains("NODATA");
    }

    private String sendAtCommand(String command, long timeoutMs) throws IOException {
        OutputStream out = bluetoothManager.getOutputStream();
        InputStream in = bluetoothManager.getInputStream();

        String formatted = command.trim().toUpperCase() + "\r";
        out.write(formatted.getBytes(StandardCharsets.US_ASCII));
        out.flush();

        StringBuilder buffer = new StringBuilder();
        long startTime = System.currentTimeMillis();

        while ((System.currentTimeMillis() - startTime) < timeoutMs) {
            if (in.available() > 0) {
                int b = in.read();
                if (b == -1) break;
                char c = (char) b;
                if (c == '>') break;
                buffer.append(c);
            } else {
                try {
                    Thread.sleep(10);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }

        return buffer.toString().replaceAll("\\s+", "").toUpperCase();
    }

    public String getNegotiatedProtocolCode() {
        return negotiatedProtocolCode;
    }

    public String getNegotiatedProtocolDescription() {
        return negotiatedProtocolDescription;
    }

    public boolean isCanProtocol() {
        return "6".equals(negotiatedProtocolCode) || "7".equals(negotiatedProtocolCode) ||
                "8".equals(negotiatedProtocolCode) || "9".equals(negotiatedProtocolCode);
    }
}