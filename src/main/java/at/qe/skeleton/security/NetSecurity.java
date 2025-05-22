package at.qe.skeleton.security;

import at.qe.skeleton.model.Userx;
import at.qe.skeleton.repositories.NetRepository;
import at.qe.skeleton.services.UserxService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component("netSecurity")
public class NetSecurity {

    @Autowired
    private NetRepository netRepository;

    @Autowired
    private UserxService userxService;

    public boolean hasAccessToNet(Long netId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("SYSTEM_ADMIN"))) {
            return true;
        }

        Userx user = userxService.getAuthenticatedUser();
        return netRepository.existsByIdAndMembersContains(netId, user);
    }
}

