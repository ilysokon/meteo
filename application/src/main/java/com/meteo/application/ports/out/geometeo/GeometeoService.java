package com.meteo.application.ports.out.geometeo;

public interface GeometeoService {
    void fetchMeasurePersistAndPublish(String deviceId, String type, String topic, int requestNumber, int allRequestNumbers);
    void fetchMeasurePersistAndPublish(String deviceId, String moduleid, String type, String topic, int requestNumber, int allRequestNumbers);
}
