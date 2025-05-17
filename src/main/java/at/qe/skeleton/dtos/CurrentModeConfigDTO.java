package at.qe.skeleton.dtos;

import at.qe.skeleton.model.ModeType;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "mode",
        visible = true
)

@JsonSubTypes({
        @JsonSubTypes.Type(value = CurrentModeConfigDefaultDTO.class, name = "DEFAULT"),
        @JsonSubTypes.Type(value = CurrentModeConfigEcoDTO.class, name = "ECO"),
        @JsonSubTypes.Type(value = TimeframeTimedDTO.class, name = "TIMED"),
        @JsonSubTypes.Type(value = TimeframeNightDTO.class, name = "NIGHT")
})
public interface CurrentModeConfigDTO {
    ModeType mode();
}
