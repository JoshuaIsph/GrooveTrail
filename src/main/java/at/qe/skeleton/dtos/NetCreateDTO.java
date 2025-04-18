package at.qe.skeleton.dtos;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type"
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = NetEcoCreateDTO.class, name = "eco"),
        @JsonSubTypes.Type(value = NetTimedCreateDTO.class, name = "timed"),
        @JsonSubTypes.Type(value = NetDefaultCreateDTO.class, name = "default")
})
public sealed interface NetCreateDTO permits NetEcoCreateDTO, NetTimedCreateDTO, NetDefaultCreateDTO {
    String name();
}