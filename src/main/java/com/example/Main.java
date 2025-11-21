package com.example;

public class Main {
    public static void main(String[] args) throws Exception {

        // 1) 앵커 시리얼 읽기
        AnchorSerialReader reader = new AnchorSerialReader("ttyUSB0", 115200);
        reader.start();

        // 2) Unity + 앱용 TCP 서버
        int tcpPort = 9000;
        AnchorTcpServer tcpServer = new AnchorTcpServer(tcpPort, reader);
        tcpServer.start();
        System.out.println("🖥 TCP 서버 실행됨: 포트 " + tcpPort);

        // 3) DataHub MQTT
        // TODO: broker 주소/토픽 확정되면 바꾸기
        String mqttBroker = "tcp://192.168.0.100:1883";
        String mqttTopic = "anchor/raw";

        AnchorMqttPublisher mqttPublisher = new AnchorMqttPublisher(reader, mqttBroker, mqttTopic);
        mqttPublisher.start();

        System.out.println("🚀 전체 서버 구동 완료 (TCP + MQTT)");

        while (true) {
            Thread.sleep(60000);
        }
    }
}
