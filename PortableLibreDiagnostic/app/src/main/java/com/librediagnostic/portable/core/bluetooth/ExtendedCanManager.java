package com.librediagnostic.portable.core.bluetooth;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class ExtendedCanManager {

    private final BluetoothManager bluetoothManager;
    private String currentHeader = "";
    private boolean isExtendedAddressing = false;

    public ExtendedCanManager(BluetoothManager bluetoothManager) {
        this.bluetoothManager = bluetoothManager;
    }

    public synchronized boolean configureStandard11BitCan(String headerId, String filterId) throws IOException {
        if (!bluetoothManager.isConnected()) {
            throw new IOException("Bluetooth hardware link is disconnected.");
        }

        if (headerId == null || headerId.length() != 3) {
            throw new IllegalArgumentException("Standard 11-bit CAN header must be 3 hex characters.");
        }

        sendAtCommand("AT SP 6");
        sendAtCommand("AT H1");
        sendAtCommand("AT CAF1");

        if (!headerId.equalsIgnoreCase(currentHeader) || isExtendedAddressing) {
            String headerResp = sendAtCommand("AT SH " + headerId.toUpperCase());
            if (!headerResp.contains("OK")) {
                return false;
            }
            currentHeader = headerId.toUpperCase();
            isExtendedAddressing = false;
        }

        if (filterId != null && filterId.length() == 3) {
            sendAtCommand("AT CRA " + filterId.toUpperCase());
        } else {
            sendAtCommand("AT AR");
        }

        return true;
    }

    public synchronized boolean configureExtended29BitCan(String extendedHeader, String rxFilter) throws IOException {
        if (!bluetoothManager.isConnected()) {
            throw new IOException("Bluetooth hardware link is disconnected.");
        }

        if (extendedHeader == null || extendedHeader.length() != 8) {
            throw new IllegalArgumentException("Extended 29-bit CAN header must be 8 hex characters.");
        }

        sendAtCommand("AT SP 7");
        sendAtCommand("AT H1");
        sendAtCommand("AT CAF1");

        String priorityAndParam = extendedHeader.substring(0, 2).toUpperCase();
        String targetAndSource = extendedHeader.substring(2, 8).toUpperCase();

        String cpResp = sendAtCommand("AT CP " + priorityAndParam);
        String shResp = sendAtCommand("AT SH " + targetAndSource);

        if (!cpResp.contains("OK") || !shResp.contains("OK")) {
            return false;
        }

        currentHeader = extendedHeader.toUpperCase();
        isExtendedAddressing = true;

        if (rxFilter != null && rxFilter.length() == 8) {
            sendAtCommand("AT CRA " + rxFilter.toUpperCase());
        } else {
            sendAtCommand("AT AR");
        }

        return true;
    }

    public synchronized boolean configureFlowControl(String fcHeader, String fcData, int mode) throws IOException {
        if (!bluetoothManager.isConnected()) {
            throw new IOException("Bluetooth hardware link is disconnected.");
        }

        if (mode < 0 || mode > 2) {
            throw new IllegalArgumentException("Flow control mode must be 0, 1, or 2.");
        }

        if (mode == 1) {
            if (fcHeader == null || fcData == null) {
                throw new IllegalArgumentException("FC Header and Data required for mode 1.");
            }
            sendAtCommand("AT FC SH " + fcHeader.toUpperCase());
            sendAtCommand("AT FC SD " + fcData.toUpperCase());
        }

        String smResp = sendAtCommand("AT FC SM " + mode);
        return smResp.contains("OK");
    }

    public synchronized void resetToDefaultObdBroadcast() throws IOException {
        if (!bluetoothManager.isConnected()) {
            return;
        }
        sendAtCommand("AT SP 0");
        sendAtCommand("AT AR");
        sendAtCommand("AT SH 7DF");
        currentHeader = "7DF";
        isExtendedAddressing = false;
    }

    public synchronized String executeRawCanFrame(String payload) throws IOException {
        if (!bluetoothManager.isConnected()) {
            throw new IOException("Cannot transmit frame: socket closed.");
        }

        OutputStream out = bluetoothManager.getOutputStream();
        InputStream in = bluetoothManager.getInputStream();

        String formattedCmd = payload.replaceAll("\\s+", "").toUpperCase() + "\r";
        out.write(formattedCmd.getBytes(StandardCharsets.US_ASCII));
        out.flush();

        return readUntilPrompt(in, 500);
    }

    private String sendAtCommand(String atCmd) throws IOException {
        OutputStream out = bluetoothManager.getOutputStream();
        InputStream in = bluetoothManager.getInputStream();

        String cmd = atCmd.trim().toUpperCase() + "\r";
        out.write(cmd.getBytes(StandardCharsets.US_ASCII));
        out.flush();

        return readUntilPrompt(in, 300);
    }

    private String readUntilPrompt(InputStream in, long timeoutMs) throws IOException {
        StringBuilder responseBuilder = new StringBuilder();
        long startTime = System.currentTimeMillis();

        while ((System.currentTimeMillis() - startTime) < timeoutMs) {
            if (in.available() > 0) {
                int readByte = in.read();
                if (readByte == -1) {
                    break;
                }
                char c = (char) readByte;
                if (c == '>') {
                    break;
                }
                responseBuilder.append(c);
            } else {
                try {
                    Thread.sleep(5);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }

        return responseBuilder.toString().replaceAll("\\s+", "").toUpperCase();
    }

    public String getCurrentHeader() {
        return currentHeader;
    }

    public boolean isExtendedAddressing() {
        return isExtendedAddressing;
    }
}
