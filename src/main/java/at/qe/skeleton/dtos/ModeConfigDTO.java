package at.qe.skeleton.dtos;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "mode",
        visible = true
)

@JsonSubTypes({
        @JsonSubTypes.Type(value = ModeConfigDefaultDTO.class, name = "DEFAULT"),
        @JsonSubTypes.Type(value = ModeConfigEcoDTO.class, name = "ECO"),
        @JsonSubTypes.Type(value = TimeframeTimedDTO.class, name = "TIMED"),
        @JsonSubTypes.Type(value = TimeframeNightDTO.class, name = "NIGHT")
})
public interface ModeConfigDTO {
}
