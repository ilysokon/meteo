package com.meteo.adapter.hivemq;

import com.meteo.adapter.persistence.cassandra.CassandraConfiguration;
import io.micronaut.context.annotation.ConfigurationProperties;
import io.micronaut.context.annotation.Requires;

@ConfigurationProperties(MqttConfiguration.PREFIX)
@Requires(property = MqttConfiguration.PREFIX)
public record MqttConfiguration(String host, String port) {
    public static final String PREFIX = "mqtt";
}
