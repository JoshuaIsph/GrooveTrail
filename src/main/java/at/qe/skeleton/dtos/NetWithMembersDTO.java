package at.qe.skeleton.dtos;

import java.util.List;

public record NetWithMembersDTO(
        Long id,
        String name,
        List<UserxDTO> members
) {
}
