package com.meteo.adapter.hivemq;

import com.hivemq.client.mqtt.datatypes.MqttQos;
import com.hivemq.client.mqtt.lifecycle.MqttDisconnectSource;
import com.hivemq.client.mqtt.mqtt5.Mqtt5AsyncClient;
import com.hivemq.client.mqtt.mqtt5.Mqtt5Client;
import com.hivemq.client.mqtt.mqtt5.message.connect.connack.Mqtt5ConnAckReasonCode;
import com.meteo.domain.model.Geometeo;
import com.meteo.netatmo.serializer.avro.AvroSerializer;
import com.meteo.netatmo.serializer.avro.model.NetatmoEvent;
import jakarta.annotation.PostConstruct;
import jakarta.inject.Singleton;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

@Singleton
public class NetatmoMqttPublisher {
    private static final Logger LOG = LoggerFactory.getLogger(NetatmoMqttPublisher.class);

    private String topic;
    private Mqtt5AsyncClient client;
    private final MqttConfiguration mqttConfiguration;
    private String clientId;

    private final AtomicBoolean connected = new AtomicBoolean(false);

    public NetatmoMqttPublisher(final MqttConfiguration mqttConfiguration) {
        this.mqttConfiguration = mqttConfiguration;
        this.clientId = "meteo";
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public String setClientId(String moduleId) {
        return clientId + "-" +moduleId;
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

    public CompletableFuture<Void> publish(byte[] avroBytes) {
        if (!connected.get()) {
            LOG.warn("Not connected yet, retrying in 3s...");
            return CompletableFuture.runAsync(() -> {
                try { TimeUnit.SECONDS.sleep(3); } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }).thenCompose(v -> publish(avroBytes)); // recursive retry
        }

        return client.publishWith()
                .topic(topic)
                .payload(avroBytes)
                .qos(MqttQos.AT_LEAST_ONCE)
                .contentType("application/avro")
                .send()
                .thenAccept(pubAck ->
                        LOG.info("Published successfully to topic: {}", topic))
                .exceptionally(e -> {
                    LOG.error("Publish failed: {}", e.getMessage());
                    return null;
                });
    }

    /**
     * Serialize the NetatmoEvent to Avro binary and publish to HiveMQ.
     */
    public CompletableFuture<Void> publish(Geometeo geometeo) {
        try {
            Optional<Map.Entry<Instant, Double>> latestEntry = geometeo.getMeasure().entrySet()
                    .stream()
                    .max(Map.Entry.comparingByKey());
            LOG.info("Latest entry: " + latestEntry);
            if (latestEntry.isPresent()) {
                var builder = NetatmoEvent.newBuilder();
                builder.setDeviceId(geometeo.getDeviceId());
                builder.setModuleId(geometeo.getModuleId());
                builder.setValue(latestEntry.get().getValue());
                builder.setTimestamp(latestEntry.get().getKey().getEpochSecond());
                NetatmoEvent event = builder.build();
                return publish(AvroSerializer.serialize(event));
            } else {
                // nothing to publish
                return CompletableFuture.completedFuture(null);
            }
        } catch (Exception e) {
            System.err.println("Avro serialization failed: " + e.getMessage());
            return CompletableFuture.failedFuture(e);
        }
    }
}
