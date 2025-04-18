package at.qe.skeleton.dtos;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type"
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = NetEcoResponseDTO.class, name = "eco"),
        @JsonSubTypes.Type(value = NetTimedResponseDTO.class, name = "timed"),
        @JsonSubTypes.Type(value = NetDefaultResponseDTO.class, name = "default")
})
public sealed interface NetResponseDTO permits NetEcoResponseDTO, NetTimedResponseDTO, NetDefaultResponseDTO {
    Long id();
    String name();
}
