package at.qe.skeleton.dtos;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import java.util.Set;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type"
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = ClusterBaseDTO.class, name = "BASE"),
        // Add your other cluster types here, for example:
        // @JsonSubTypes.Type(value = SpecialClusterDTO.class, name = "SPECIAL"),
        // @JsonSubTypes.Type(value = AnotherClusterDTO.class, name = "ANOTHER"),
})
public sealed interface ClusterDTO permits ClusterBaseDTO, ClusterEcoDTO, ClusterTimedDTO {
    Long id();
    String name();
    Long netId();
    Long playlistId();
    Set<Long> rasperryIds();
}