package com.meteo.netatmo.serializer.avro;

import org.apache.avro.io.BinaryEncoder;
import org.apache.avro.io.DatumWriter;
import org.apache.avro.io.EncoderFactory;
import org.apache.avro.specific.SpecificDatumWriter;
import org.apache.avro.util.ClassSecurityValidator;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class AvroSerializer {
    static {
        // Trust your generated Avro classes — required since Avro 1.11.x
        // Set before any Avro serialization — works with all Avro 1.11.x versions
        System.setProperty(
                "org.apache.avro.SERIALIZABLE_PACKAGES",
                "com.meteo.netatmo.serializer.avro.model"
        );
    }

    /**
     * Serializes any Avro SpecificRecord to a byte array (binary encoding).
     */
    public static <T extends org.apache.avro.specific.SpecificRecord> byte[] serialize(T record)
            throws IOException {

        DatumWriter<T> writer = new SpecificDatumWriter<>(record.getSchema());
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        BinaryEncoder encoder = EncoderFactory.get().binaryEncoder(out, null);
        writer.write(record, encoder);
        encoder.flush();
        return out.toByteArray();
    }
}
