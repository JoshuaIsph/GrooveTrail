package at.qe.skeleton.dtos;

import at.qe.skeleton.model.UserxRole;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Set;

/**
 * Reduced data transfer object for the Userx Entity in the create endpoint.
 *
 * This class is part of the skeleton project provided for students of the course "Software
 * Architecture" offered by Innsbruck University.
 */
public record UserxCreateDTO(
    String username,
    String password,
    String firstName,
    String lastName,
    String email,
    String phone,
    boolean enabled,
    @ArraySchema(schema = @Schema(implementation = UserxRole.class))
    Set<UserxRole> roles
) {}
