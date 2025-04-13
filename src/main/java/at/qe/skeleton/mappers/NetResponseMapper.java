package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.NetResponseDTO;
import at.qe.skeleton.dtos.NetDefaultResponseDTO;
import at.qe.skeleton.dtos.NetTimedResponseDTO;
import at.qe.skeleton.dtos.NetEcoResponseDTO;
import at.qe.skeleton.model.EcoNet;
import at.qe.skeleton.model.Net;
import at.qe.skeleton.model.TimedPlaybackNet;
import org.springframework.stereotype.Service;

@Service
public class NetResponseMapper implements DTOMapper<Net, NetResponseDTO> {

    @Override
    public NetResponseDTO mapTo(Net net) {
        if (net instanceof EcoNet eco) {
            return new NetEcoResponseDTO(
                    eco.getId(),
                    eco.getName(),
                    eco.getTimeoutDuration().toMillis()
            );
        } else if (net instanceof TimedPlaybackNet timed) {
            return new NetTimedResponseDTO(
                    timed.getId(),
                    timed.getName(),
                    timed.getStartTime(),
                    timed.getEndTime(),
                    timed.getPlaylist() != null ? timed.getPlaylist().getName() : null
            );
        } else {
            return new NetDefaultResponseDTO(
                    net.getId(),
                    net.getName()
            );
        }
    }

    @Override
    public Net mapFrom(NetResponseDTO dto) {
        throw new UnsupportedOperationException("Reverse mapping not supported.");
    }
}
