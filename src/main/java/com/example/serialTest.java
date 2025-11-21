package com.example;

import com.fazecast.jSerialComm.SerialPort;

public class serialTest {
    public static void main(String[] args) {
        SerialPort[] ports = SerialPort.getCommPorts();
        System.out.println("Available ports:");
        for (SerialPort port : ports) {
            System.out.println(" - " + port.getSystemPortName()
                    + " / " + port.getDescriptivePortName());
        }
    }
}
