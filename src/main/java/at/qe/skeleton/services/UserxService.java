package at.qe.skeleton.services;

import at.qe.skeleton.exceptions.UsernameDuplicateException;
import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.model.Userx;
import at.qe.skeleton.repositories.UserxRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;

/**
 * Service for accessing and manipulating user data.
 *
 * This class is part of the skeleton project provided for students of the course "Software
 * Engineering" offered by Innsbruck University.
 */
@Service
public class UserxService implements UserDetailsService {

  private final UserxRepository userRepository;

  private final PasswordEncoder passwordEncoder;

  @Autowired
  public UserxService(UserxRepository userRepository, PasswordEncoder passwordEncoder) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
  }

  /**
   * Returns a collection of all users.
   *
   * @return the userx collection
   */
  @PreAuthorize("hasAnyAuthority('SYSTEM_ADMIN', 'NET_ADMIN')")
  public Collection<Userx> getAllUsers() {
    return userRepository.findAll();
  }

  /**
   * Loads a single user identified by its id.
   *
   * @param id the id to search for
   * @return the user with the id
   */
  @PreAuthorize("hasAnyAuthority('SYSTEM_ADMIN', 'NET_ADMIN')")
  public Optional<Userx> loadUser(Long id) {
    return userRepository.findById(id);
  }

  /**
   * Get a single user identified by its id.
   *
   * @param id the id of the user
   * @return the user with the id
   */
  @PreAuthorize("hasAnyAuthority('SYSTEM_ADMIN', 'NET_ADMIN')")
  public Userx getUser(Long id) {
    return userRepository.findById(id)
            .orElseThrow(() -> new UsernameNotFoundException("User not found with id: " + id));
  }

  /**
   * Saves the user. This method will also set {@link Userx#createDate} for new entities or
   * {@link Userx#updateDate} for updated entities. The user requesting this operation will also be
   * stored as {@link Userx#createDate} or {@link Userx#updateUser} respectively.
   *
   * @param user the user to save
   * @return the updated user
   */
  @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
  public Userx saveUser(Userx user) {
    if (user.isNew()) {
      if (userRepository.existsByUsername(user.getUsername())) {
        throw new UsernameDuplicateException("Username " + user.getUsername() + " not available");
      }
      user.setPassword(passwordEncoder.encode(user.getPassword()));
      user.setCreateUser(getAuthenticatedUser());
    } else {
      user.setUpdateUser(getAuthenticatedUser());
    }
    return userRepository.save(user);
  }

  /**
   * Update the favorite playlists of a user
   * @param user the user to update
   * @param updatedFavorites the updated set of playlists
   */
  @Transactional
  public void updateFavoritePlaylists(Userx user, Set<Playlist> updatedFavorites) {
    Userx persistentUser = userRepository.findById(user.getId())
            .orElseThrow(() -> new UsernameNotFoundException("User not found with id: " + user.getId()));

    persistentUser.setFavoritePlaylists(updatedFavorites);
    userRepository.save(persistentUser);
  }


  /**
   * Deletes the user.
   *
   * @param user the user to delete
   */
  @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
  public void deleteUser(Userx user) {
    // :TODO: write some audit log stating who and when this user was permanently deleted.
    Optional<Userx> userOpt = userRepository.findById(user.getId());
    userOpt.ifPresent(userx -> userRepository.delete(userx));
  }

  public Userx getUserByUsername(String username) {
    return userRepository.findFirstByUsername(username).orElse(null);
  }

  /**
   * Returns the currently authenticated user.
   *
   * @return the authenticated user or null
   */
  @Transactional(readOnly = true)
  public Userx getAuthenticatedUser() {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    return userRepository.findFirstByUsername(auth.getName()).orElse(null);
  }

  /**
   * Loads a user by its username. Required for JWT authentication.
   *
   * @param username the username identifying the user whose data is required.
   * @return the user with the given username and their details.
   * @throws UsernameNotFoundException
   */
  @Override
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    return userRepository.findFirstByUsername(username)
        .orElseThrow(() -> new UsernameNotFoundException("User not found"));
  }
}
