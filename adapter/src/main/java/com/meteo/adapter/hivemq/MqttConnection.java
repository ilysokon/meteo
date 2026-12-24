package com.meteo.adapter.hivemq;

import com.hivemq.client.mqtt.lifecycle.MqttDisconnectSource;
import com.hivemq.client.mqtt.mqtt5.Mqtt5AsyncClient;
import com.hivemq.client.mqtt.mqtt5.Mqtt5Client;
import com.hivemq.client.mqtt.mqtt5.message.connect.connack.Mqtt5ConnAckReasonCode;
import jakarta.annotation.PostConstruct;
import jakarta.inject.Singleton;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

@Singleton
public class MqttConnection {
    private static final Logger LOG = LoggerFactory.getLogger(MqttConnection.class);

    private Mqtt5AsyncClient client;
    private final String clientId;
    private final MqttConfiguration mqttConfiguration;

    private final AtomicBoolean connected = new AtomicBoolean(false);

    public MqttConnection(MqttConfiguration mqttConfiguration) {
        this.mqttConfiguration = mqttConfiguration;
        this.clientId = "meteo" + "-" + System.getenv("ROOM_NAME");
    }

    @PostConstruct
    public void connect() {
        LOG.info("Starting MQTT client with ID: {}", clientId);

        client = Mqtt5Client.builder()
                .identifier(clientId)
                .serverHost(mqttConfiguration.host())
                .serverPort(Integer.parseInt(mqttConfiguration.port()))

                // ✅ Auto-reconnect with backoff
                .automaticReconnect()
                .initialDelay(3, TimeUnit.SECONDS)
                .maxDelay(60, TimeUnit.SECONDS)
                .applyAutomaticReconnect()

                // ✅ Connection state listeners with full reason logging
                .addConnectedListener(ctx -> {
                    connected.set(true);
                    LOG.info("MQTT connected. ClientID: {}, Host: {}", clientId, mqttConfiguration.host());
                })
                .addDisconnectedListener(ctx -> {
                    connected.set(false);
                    MqttDisconnectSource source = ctx.getSource();
                    String cause = ctx.getCause() != null
                            ? ctx.getCause().getMessage() : "unknown";

                    if (source == MqttDisconnectSource.SERVER) {
                        // HiveMQ kicked us — LOG the reason to diagnose
                        LOG.error("HiveMQ closed the connection. Cause: {}. " +
                                "Check HiveMQ LOGs for CLIENT_ID: {}", cause, clientId);
                    } else if (source == MqttDisconnectSource.CLIENT) {
                        LOG.info("Client disconnected intentionally.");
                    } else {
                        // Network issue
                        LOG.warn("Connection lost (network). Cause: {}. Reconnecting...", cause);
                    }
                })
                .buildAsync();

        // ✅ Block until first connection is established
        client.connectWith()
                // ✅ Keep-alive: send PINGREQ every 60s to prevent idle disconnect
                // With 15-30min message gaps this is essential
                .keepAlive(60)
                .send()
                .whenComplete((connAck, throwable) -> {
                    if (throwable != null) {
                        LOG.error("Initial connection failed: {}", throwable.getMessage());
                    } else if (connAck.getReasonCode() != Mqtt5ConnAckReasonCode.SUCCESS) {
                        // ✅ LOG the exact CONNACK reason code from HiveMQ
                        LOG.error("HiveMQ rejected connection. Reason: {}",
                                connAck.getReasonCode());
                    } else {
                        LOG.info("MQTT client ready.");
                    }
                })
                .join(); // wait before app starts serving
    }
    public Mqtt5AsyncClient getClient() {
        return client;
    }

    public boolean isConnected() {
        return connected.get();
    }
}
