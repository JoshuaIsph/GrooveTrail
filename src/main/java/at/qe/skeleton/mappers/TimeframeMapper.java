package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.TimeframeDTO;
import at.qe.skeleton.dtos.TimeframeNightDTO;
import at.qe.skeleton.model.ModeType;
import at.qe.skeleton.model.Timeframe;
import at.qe.skeleton.dtos.TimeframeTimedDTO;
import org.springframework.stereotype.Component;

@Component
public class TimeframeMapper implements DTOMapper<Timeframe, TimeframeDTO> {
    @Override
    public TimeframeDTO mapTo(Timeframe entity) {
        if (entity.getMode() == ModeType.NIGHT) {
            return new TimeframeNightDTO(
                    entity.getId(),
                    entity.getName(),
                    entity.getStartTime(),
                    entity.getEndTime()
            );
        } else if (entity.getMode() == ModeType.TIMED) {
            return new TimeframeTimedDTO(
                    entity.getId(),
                    entity.getName(),
                    entity.getStartTime(),
                    entity.getEndTime()
            );
        } else {
            throw new IllegalArgumentException("Timeframe must be of type NIGHT or TIMED");
        }
    }
    @Override
    public Timeframe mapFrom(TimeframeDTO dto) {
        Timeframe timeframe = new Timeframe();
        timeframe.setMode(dto.mode());
        timeframe.setName(dto.name());
        timeframe.setStartTime(dto.startTime());
        timeframe.setEndTime(dto.endTime());
        return timeframe;
    }
}
