package at.qe.skeleton.tests.utils;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Arrays;
import java.util.List;

public class TestSecurityUtils {

    public static void authenticateAs(String username, String... authorities) {
        List<GrantedAuthority> auths = Arrays.stream(authorities)
                .map(role -> (GrantedAuthority) () -> role)
                .toList();

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(username, "password", auths)
        );
    }

    public static void clearAuthentication() {
        SecurityContextHolder.clearContext();
    }
}
