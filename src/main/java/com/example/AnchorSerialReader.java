package com.example;

import com.fazecast.jSerialComm.SerialPort;
import com.fazecast.jSerialComm.SerialPortTimeoutException;

import java.io.InputStream;

public class AnchorSerialReader {

    private final String portName;   // 예: "ttyUSB0"
    private final int baudRate;      // 예: 115200
    private volatile String latestLine = "";

    public AnchorSerialReader(String portName, int baudRate) {
        this.portName = portName;
        this.baudRate = baudRate;
    }

    public void start() {
        new Thread(this::readLoop, "AnchorSerialReader").start();
    }

    private void readLoop() {
        SerialPort port = SerialPort.getCommPort("/dev/" + portName);

        port.setBaudRate(baudRate);
        port.setNumDataBits(8);
        port.setNumStopBits(SerialPort.ONE_STOP_BIT);
        port.setParity(SerialPort.NO_PARITY);

        // 🔥 타임아웃 설정 (읽기 무한대, 쓰기 안씀)
        port.setComPortTimeouts(SerialPort.TIMEOUT_READ_BLOCKING, 0, 0);

        if (!port.openPort()) {
            System.err.println("❌ 시리얼 포트를 열 수 없습니다: " + portName);
            return;
        }

        System.out.println("✅ Serial Port Open: " + port.getSystemPortName());

        try {
            StringBuilder buffer = new StringBuilder();
            byte[] readBuffer = new byte[1];
            InputStream in = port.getInputStream();

            while (true) {
                int numRead;
                try {
                    numRead = in.read(readBuffer);
                } catch (SerialPortTimeoutException e) {
                    // ⛔️ 타임아웃은 무시하고 다시 읽기
                    continue;
                }

                if (numRead <= 0) {
                    // 포트가 닫혔거나 아직 데이터 없음
                    continue;
                }

                char c = (char) readBuffer[0];
                buffer.append(c);

                // 앵커 출력이 \n 로 끝나니까 이걸 기준으로 한 줄 만들기
                if (c == '\n') {
                    String line = buffer.toString().trim();
                    buffer.setLength(0);

                    if (!line.isEmpty()) {
                        latestLine = line;
                        System.out.println("📡 Serial recv: " + line);
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            port.closePort();
        }
    }

    public String getLatestLine() {
        return latestLine;
    }
}
