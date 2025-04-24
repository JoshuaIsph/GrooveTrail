package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.model.*;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class NetUpdateMapper {
    public Net update(Net existing, NetCreateDTO dto) {
        return switch (dto) {
            case NetEcoCreateDTO eco -> {
                if (existing instanceof EcoNet ecoNet) {
                    ecoNet.setName(eco.name());
                    ecoNet.setTimeoutDuration(Duration.ofMillis(eco.timeout()));
                    yield ecoNet;
                }
                throw new IllegalArgumentException("Expected EcoNet but found different type.");
            }

            case NetTimedCreateDTO timed -> {
                if (existing instanceof TimedPlaybackNet timedNet) {
                    timedNet.setName(timed.name());
                    timedNet.setStartTime(timed.startTime());
                    timedNet.setEndTime(timed.endTime());
                    yield timedNet;
                }
                throw new IllegalArgumentException("Expected TimedPlaybackNet but found different type.");
            }

            case NetDefaultCreateDTO def -> {
                if (!(existing instanceof EcoNet || existing instanceof TimedPlaybackNet)) {
                    existing.setName(def.name());
                    yield existing;
                }
                throw new IllegalArgumentException("Expected default Net but found subclass.");
            }
        };
    }

}
