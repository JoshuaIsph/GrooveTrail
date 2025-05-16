package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.exceptions.EntityNotFoundException;
import at.qe.skeleton.model.*;
import at.qe.skeleton.services.TimeframeService;
import org.springframework.stereotype.Component;

@Component
public class ModeConfigMapper implements DTOMapper<ModeConfig, ModeConfigDTO> {
    private final TimeframeService timeframeService;

    public ModeConfigMapper(TimeframeService timeframeService) {
        this.timeframeService = timeframeService;
    }

    @Override
    public ModeConfigDTO mapTo(ModeConfig entity) {
        if (entity == null) {
            return null;
        }
        return switch (entity.getActiveMode()) {
            case ECO -> new ModeConfigEcoDTO(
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
            case DEFAULT -> new ModeConfigDefaultDTO();
        };
    }

    @Override
    public ModeConfig mapFrom(ModeConfigDTO dto) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public ModeConfig mapFromRequest(ModeConfigRequestDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("ModeConfigRequestDTO must not be null");
        }
        Timeframe nightTimeframe = timeframeService.getTimeframe(dto.nightTimeframeId())
                .orElseThrow(() -> new EntityNotFoundException("Timeframe with ID " + dto.nightTimeframeId() + " not found"));
        Timeframe selectedTimedTimeframe = timeframeService.getTimeframe(dto.timedTimeframeId ())
                .orElseThrow(
                        () -> new EntityNotFoundException("Timeframe with ID " + dto.timedTimeframeId() + " not found"));
        ModeConfig config = new ModeConfig();
        config.setActiveMode(dto.activeMode() == null ? ModeType.DEFAULT : dto.activeMode());
        config.setEcoTimeout(dto.timeout());
        config.setSelectedTimedTimeframe(selectedTimedTimeframe);
        config.setNightTimeframe(nightTimeframe);

        return config;
    }


}
