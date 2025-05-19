package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.ModeConfigDTO;
import at.qe.skeleton.model.ModeConfig;
import at.qe.skeleton.model.TimedPlayback;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ModeConfigMapper implements DTOMapper<ModeConfig, ModeConfigDTO> {

    private final TimedPlaybackMapper timedPlaybackMapper;

    public ModeConfigMapper(TimedPlaybackMapper timedPlaybackMapper) {
        this.timedPlaybackMapper = timedPlaybackMapper;
    }

    @Override
    public ModeConfigDTO mapTo(ModeConfig entity) {

        if (entity == null) {
            return null;
        }

        if (entity.getAssignedTimedPlaybacks() == null) {
            entity.setAssignedTimedPlaybacks(new ArrayList<>());
        }

        return new ModeConfigDTO(
                entity.getEcoTimeout(),
                entity.isEco(),
                entity.isNightMode(),
                entity.getNightStartTime(),
                entity.getNightEndTime(),
                entity.getAssignedTimedPlaybacks().stream().map(timedPlaybackMapper::mapTo).toList()
        );
    }

    @Override
    public ModeConfig mapFrom(ModeConfigDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("ModeConfigDTO must not be null");
        }

        ModeConfig config = new ModeConfig();
        config.setEcoTimeout(dto.timeout());
        config.setEco(dto.eco());
        config.setNightMode(dto.nightMode());
        config.setNightStartTime(dto.nightStartTime());
        config.setNightEndTime(dto.nightEndTime());
        if (dto.assignedTimedPlaybacks() != null) {
            config.setAssignedTimedPlaybacks(dto.assignedTimedPlaybacks().stream().map(timedPlaybackMapper::mapFrom).toList());
        } else {
            config.setAssignedTimedPlaybacks(new ArrayList<>());
        }

        return config;
    }
}
