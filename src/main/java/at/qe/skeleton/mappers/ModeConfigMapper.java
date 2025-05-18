package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.ModeConfigDTO;
import at.qe.skeleton.model.ModeConfig;
import org.springframework.stereotype.Service;

@Service
public class ModeConfigMapper implements DTOMapper<ModeConfig, ModeConfigDTO> {

    @Override
    public ModeConfigDTO mapTo(ModeConfig entity) {

        if (entity == null) {
            return null;
        }

        return new ModeConfigDTO(
                entity.getEcoTimeout(),
                entity.isEco(),
                entity.isNightMode(),
                entity.isTimedPlayback(),
                entity.getNightStartTime(),
                entity.getNightEndTime());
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
        config.setTimedPlayback(dto.timedPlayback());
        config.setNightStartTime(dto.nightStartTime());
        config.setNightEndTime(dto.nightEndTime());

        return config;
    }
}
