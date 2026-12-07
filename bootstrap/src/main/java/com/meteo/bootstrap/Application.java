package com.meteo.bootstrap;

import io.micronaut.runtime.Micronaut;

public class Application {

    static void main(String[] args) {
        // Must be set BEFORE anything else — before Micronaut context starts
        System.setProperty(
                "org.apache.avro.SERIALIZABLE_PACKAGES",
                "com.meteo.netatmo.serializer.avro.model"
        );
        Micronaut.run(Application.class, args);
    }
}