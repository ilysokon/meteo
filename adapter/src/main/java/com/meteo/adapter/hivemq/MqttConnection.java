package com.meteo.adapter.hivemq;

import com.hivemq.client.mqtt.mqtt5.Mqtt5AsyncClient;
import com.hivemq.client.mqtt.mqtt5.Mqtt5Client;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.inject.Singleton;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.TimeUnit;

@Singleton
public class MqttConnection {
    private static final Logger LOG = LoggerFactory.getLogger(MqttConnection.class);

    private final String host;
    private final int port;
    private final String clientId;
    private Mqtt5AsyncClient client;

    public MqttConnection(MqttConfiguration mqttConfiguration) {
        this.host = mqttConfiguration.mqttHost();
        this.port = Integer.parseInt(mqttConfiguration.mqttPort());
        this.clientId = "meteo";
    }

    @PostConstruct
    public void connect() {
        client = Mqtt5Client.builder()
                .identifier(clientId)
                .serverHost(host)
                .serverPort(port)
                .automaticReconnect()
                .initialDelay(1, TimeUnit.SECONDS)
                .maxDelay(60, TimeUnit.SECONDS)
                .applyAutomaticReconnect()
                .addConnectedListener(ctx ->
                        LOG.info("MQTT connected to " + host))
                .addDisconnectedListener(ctx ->
                        LOG.info("MQTT disconnected, reconnecting..."))
                .buildAsync();

        client.connect()
                .thenRun(() -> LOG.info("MQTT client ready."))
                .exceptionally(e -> {
                    LOG.error("Initial connect failed: " + e.getMessage());
                    return null;
                });
    }

    Mqtt5AsyncClient getClient() {
        return client;
    }

    @PreDestroy
    public void disconnect() {
        client.disconnect()
                .thenRun(() -> System.out.println("MQTT client disconnected cleanly."));
    }
}
