package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.model.*;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class NetCreateMapper implements DTOMapper<Net, NetCreateDTO> {

    @Override
    public NetCreateDTO mapTo(Net entity) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public Net mapFrom(NetCreateDTO dto) {
        return switch (dto) {
            case NetEcoCreateDTO eco -> {
                EcoNet ecoNet = new EcoNet();
                ecoNet.setName(eco.name());
                ecoNet.setTimeoutDuration(Duration.ofMillis(eco.timeout()));
                yield ecoNet;
            }
            case NetTimedCreateDTO timed -> {
                TimedPlaybackNet timedNet = new TimedPlaybackNet();
                timedNet.setName(timed.name());
                timedNet.setStartTime(timed.startTime());
                timedNet.setEndTime(timed.endTime());
                // Playlist left out for now
                yield timedNet;
            }
            case NetDefaultCreateDTO def -> {
                Net net = new Net();
                net.setName(def.name());
                yield net;
            }
        };
    }

}
