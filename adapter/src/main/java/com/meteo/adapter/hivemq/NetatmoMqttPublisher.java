package com.meteo.adapter.hivemq;

import com.hivemq.client.mqtt.datatypes.MqttQos;

import com.meteo.domain.model.Geometeo;
import com.meteo.netatmo.serializer.avro.AvroSerializer;
import com.meteo.netatmo.serializer.avro.model.NetatmoEvent;
import jakarta.inject.Singleton;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

@Singleton
public class NetatmoMqttPublisher {
    private static final Logger LOG = LoggerFactory.getLogger(NetatmoMqttPublisher.class);

    private final String topic;
    private final MqttConnection mqttConnection;

    public NetatmoMqttPublisher(final MqttConnection mqttConnection, final String topic) {
        this.mqttConnection = mqttConnection;
        this.topic = topic;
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
                byte[] avroBytes = AvroSerializer.serialize(event);

                return mqttConnection.getClient().publishWith()
                        .topic(topic)
                        .payload(avroBytes)
                        .qos(MqttQos.AT_LEAST_ONCE)
                        // Tell the subscriber the content is Avro binary
                        .contentType("application/avro")
                        .send()
                        .thenAccept(pubAck ->
                                LOG.info("Published Avro event for device: "
                                        + geometeo.getDeviceId()))
                        .exceptionally(e -> {
                            LOG.error("Publish failed: " + e.getMessage());
                            return null;
                        });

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
