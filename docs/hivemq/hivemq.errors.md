22:20:11.081 [ForkJoinPool.commonPool-worker-7] INFO  c.m.a.hivemq.NetatmoMqttPublisher - Latest entry: Optional[2026-12-07T22:10:10Z=18.9]
Avro serialization failed: Forbidden com.meteo.netatmo.serializer.avro.model.NetatmoEvent! This class is not trusted to be included in Avro schemas. You may either use the system properties org.apache.avro.SERIALIZABLE_CLASSES and org.apache.avro.SERIALIZABLE_PACKAGES to set the comma separated list of the classes or packages you trust, or you can set them via the API (see org.apache.avro.util.ClassSecurityValidator).
    This is an Avro security restriction introduced in Avro 1.11.x — generated classes must be explicitly trusted before serialization. Easy fix:

```java

public class AvroSerializer {
    static {
        // Trust your generated Avro classes — required since Avro 1.11.x
        // Set before any Avro serialization — works with all Avro 1.11.x versions
        System.setProperty(
                "org.apache.avro.SERIALIZABLE_PACKAGES",
                "com.meteo.netatmo.serializer.avro.model"
        );
    }
    
    // ...
}
```    
public class AvroSerializer {
    static {
    // Trust your generated Avro classes — required since Avro 1.11.x
    // Set before any Avro serialization — works with all Avro 1.11.x versions
    System.setProperty(
    "org.apache.avro.SERIALIZABLE_PACKAGES",
    "com.meteo.netatmo.serializer.avro.model"
    );
    }