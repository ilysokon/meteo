package com.meteo.adapter.hivemq;

import com.hivemq.client.mqtt.datatypes.MqttQos;
import com.meteo.domain.model.Geometeo;
import com.meteo.netatmo.serializer.avro.AvroSerializer;
import com.meteo.netatmo.serializer.avro.model.NetatmoEvent;
import io.micronaut.context.annotation.Prototype;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@Prototype
public class NetatmoMqttPublisher {
    private static final Logger LOG = LoggerFactory.getLogger(NetatmoMqttPublisher.class);

    private final String topic;
    private final MqttConnection mqttConnection;

    public NetatmoMqttPublisher(final MqttConnection mqttConnection, final String topic) {
        this.mqttConnection = mqttConnection;
        this.topic = topic;
    }

    public CompletableFuture<Void> publish(byte[] avroBytes) {
        if (!mqttConnection.isConnected()) {
            LOG.warn("Not connected yet, retrying in 3s...");
            return CompletableFuture.runAsync(() -> {
                try { TimeUnit.SECONDS.sleep(3); } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }).thenCompose(v -> publish(avroBytes)); // recursive retry
        }

        return mqttConnection.getClient().publishWith()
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
