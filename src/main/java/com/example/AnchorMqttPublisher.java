package com.example;

import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;

public class AnchorMqttPublisher {

    private final AnchorSerialReader reader;
    private final String brokerUrl;
    private final String topic;
    private volatile boolean running = true;

    public AnchorMqttPublisher(AnchorSerialReader reader, String brokerUrl, String topic) {
        this.reader = reader;
        this.brokerUrl = brokerUrl;
        this.topic = topic;
    }

    public void start() {
        new Thread(this::publishLoop, "MQTT-Publisher").start();
    }

    private void publishLoop() {
        try {
            String clientId = "anchor-pi-" + System.currentTimeMillis();
            MqttClient client = new MqttClient(brokerUrl, clientId);
            MqttConnectOptions options = new MqttConnectOptions();
            options.setAutomaticReconnect(true);
            options.setCleanSession(true);

            System.out.println("🔌 MQTT 브로커 접속 시도: " + brokerUrl);
            client.connect(options);
            System.out.println("✅ MQTT 연결 완료, topic = " + topic);

            String lastSent = "";
            while (running) {
                try {
                    String cur = reader.getLatestLine();
                    if (cur != null && !cur.isEmpty() && !cur.equals(lastSent)) {
                        MqttMessage msg = new MqttMessage(cur.getBytes());
                        msg.setQos(0);
                        client.publish(topic, msg);

                        lastSent = cur;
                        System.out.println("📤 MQTT publish: " + cur);
                    }
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    break;
                }
            }

            client.disconnect();
            client.close();
        } catch (MqttException e) {
            System.out.println("⚠ MQTT 에러: " + e.getMessage());
        }
    }

    public void stop() {
        running = false;
    }
}
