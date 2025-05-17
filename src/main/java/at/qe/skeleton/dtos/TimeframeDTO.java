package at.qe.skeleton.dtos;

import at.qe.skeleton.model.ModeType;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import java.time.LocalTime;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "mode",
        visible = true
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = TimeframeNightDTO.class, name = "NIGHT"),
        @JsonSubTypes.Type(value = TimeframeTimedDTO.class, name = "TIMED")
})
public interface TimeframeDTO {
    ModeType mode();
    Long id();
    String name();
    LocalTime startTime();
    LocalTime endTime();
}
