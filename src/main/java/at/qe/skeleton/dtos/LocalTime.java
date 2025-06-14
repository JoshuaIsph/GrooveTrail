package at.qe.skeleton.dtos;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * A structured representation of a time value with hour, minute, second, and nanosecond fields.
 * Can be used in OpenAPI documentation or as a DTO wrapper.
 */
@Schema(name = "LocalTime", description = "Structured time with hour, minute, second, and nanosecond components.")
public class LocalTime {

    @Schema(description = "Hour (0-23)", example = "14")
    public int hour;

    @Schema(description = "Minute (0-59)", example = "30")
    public int minute;

    @Schema(description = "Second (0-59)", example = "0")
    public int second;

    @Schema(description = "Nanoseconds (0-999_999_999)", example = "0")
    public int nano;

    public LocalTime() {
    }

    public LocalTime(java.time.LocalTime time) {
        this.hour = time.getHour();
        this.minute = time.getMinute();
        this.second = time.getSecond();
        this.nano = time.getNano();
    }

    public java.time.LocalTime toLocalTime() {
        return java.time.LocalTime.of(hour, minute, second, nano);
    }

    public static LocalTime from(java.time.LocalTime time) {
        return new LocalTime(time);
    }
}
