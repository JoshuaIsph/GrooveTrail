package at.qe.skeleton.dtos;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type"
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = ClusterBaseCreateDTO.class, name = "BASE"),
        @JsonSubTypes.Type(value = ClusterEcoCreateDTO.class , name = "ECO"),
        @JsonSubTypes.Type(value = ClusterTimedCreateDTO.class , name = "TIMED"),
})
public sealed interface ClusterCreateDTO permits ClusterBaseCreateDTO, ClusterEcoCreateDTO, ClusterTimedCreateDTO {
    String name();
    Long netId();
    Long playlistId();
}