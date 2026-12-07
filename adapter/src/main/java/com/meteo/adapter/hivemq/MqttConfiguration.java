package com.meteo.adapter.hivemq;

import com.meteo.adapter.persistence.cassandra.CassandraConfiguration;
import io.micronaut.context.annotation.ConfigurationProperties;
import io.micronaut.context.annotation.Requires;

@ConfigurationProperties(CassandraConfiguration.PREFIX)
@Requires(property = CassandraConfiguration.PREFIX)
public record MqttConfiguration(String mqttHost, String mqttPort) {
    public static final String PREFIX = "mqtt";
}
