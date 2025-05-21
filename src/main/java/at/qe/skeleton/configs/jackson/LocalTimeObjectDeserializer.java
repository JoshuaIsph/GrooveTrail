package at.qe.skeleton.configs.jackson;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

public class LocalTimeObjectDeserializer extends StdDeserializer<LocalTime> {

    public LocalTimeObjectDeserializer() {
        super(LocalTime.class);
    }

    @Override
    public LocalTime deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        JsonNode node = p.getCodec().readTree(p);

        if (node.isTextual()) {
            // e.g., "14:30"
            try {
                return LocalTime.parse(node.asText());
            } catch (DateTimeParseException e) {
                throw new IOException("Invalid time format: " + node.asText(), e);
            }
        }

        if (node.isObject()) {
            // e.g., { "hour": 14, "minute": 30 }
            int hour = node.get("hour").asInt();
            int minute = node.get("minute").asInt();
            int second = node.has("second") ? node.get("second").asInt() : 0;
            int nano = node.has("nano") ? node.get("nano").asInt() : 0;
            return LocalTime.of(hour, minute, second, nano);
        }

        throw new IOException("Unsupported LocalTime input: must be string or object");
    }
}
