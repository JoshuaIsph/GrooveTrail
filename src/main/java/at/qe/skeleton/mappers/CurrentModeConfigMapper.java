package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.model.*;
import org.springframework.stereotype.Component;

@Component
public class CurrentModeConfigMapper implements DTOMapper<ModeConfig, CurrentModeConfigDTO> {
    @Override
    public CurrentModeConfigDTO mapTo(ModeConfig entity) {
        if (entity == null) {
            return null;
        }
        return switch (entity.getActiveMode()) {
            case ECO -> new CurrentModeConfigEcoDTO(
                    entity.getEcoTimeout()
            );
            case NIGHT -> new TimeframeNightDTO(
                    entity.getNightTimeframe().getId(),
                    entity.getNightTimeframe().getName(),
                    entity.getNightTimeframe().getStartTime(),
                    entity.getNightTimeframe().getEndTime()
            );
            case TIMED -> new TimeframeTimedDTO(
                    entity.getSelectedTimedTimeframe().getId(),
                    entity.getSelectedTimedTimeframe().getName(),
                    entity.getSelectedTimedTimeframe().getStartTime(),
                    entity.getSelectedTimedTimeframe().getEndTime()
            );
            case DEFAULT -> new CurrentModeConfigDefaultDTO();
        };
    }

    @Override
    public ModeConfig mapFrom(CurrentModeConfigDTO dto) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
