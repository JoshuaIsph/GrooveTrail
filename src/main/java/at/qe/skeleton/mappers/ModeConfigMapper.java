package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.ModeConfigDTO;
import at.qe.skeleton.exceptions.EntityNotFoundException;
import at.qe.skeleton.model.ModeConfig;
import at.qe.skeleton.model.ModeType;
import at.qe.skeleton.model.Timeframe;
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
        return new ModeConfigDTO(
                entity.getActiveMode(),
                entity.getEcoTimeout(),
                entity.getSelectedTimedTimeframe() != null ? entity.getSelectedTimedTimeframe().getId() : null,
                entity.getNightTimeframe() != null ? entity.getNightTimeframe().getId() : null
        );
    }
    @Override
    public ModeConfig mapFrom(ModeConfigDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("ModeConfigRequestDTO must not be null");
        }
        Timeframe nightTimeframe = timeframeService.getTimeframe(dto.nightTimeframeId())
                .orElseThrow(() -> new EntityNotFoundException("Timeframe with ID " + dto.nightTimeframeId() + " not found"));
        Timeframe selectedTimedTimeframe = timeframeService.getTimeframe(dto.timedTimeframeId ())
                .orElseThrow(() -> new EntityNotFoundException("Timeframe with ID " + dto.timedTimeframeId() + " not found"));
        ModeConfig config = new ModeConfig();
        config.setActiveMode(dto.activeMode() == null ? ModeType.DEFAULT : dto.activeMode());
        config.setEcoTimeout(dto.timeout());
        config.setSelectedTimedTimeframe(selectedTimedTimeframe);
        config.setNightTimeframe(nightTimeframe);

        return config;
    }
}
