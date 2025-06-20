package at.qe.skeleton.configs;

import org.springframework.beans.factory.BeanCreationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer.FrameOptionsConfig;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import javax.sql.DataSource;
import java.util.Arrays;
import java.util.List;

/**
 * Spring configuration for web security.
 * <p>
 * This class is part of the skeleton project provided for students of the course "Software
 * Engineering" offered by Innsbruck University.
 */

@Configuration
@EnableMethodSecurity
public class WebSecurityConfig {

  private final TokenAuthenticationFilter tokenAuthenticationFilter;
  DataSource dataSource;

  @Value("${cors.allowed-origins}")
  private String allowedOrigins;
  @Value("${cors.allowed-methods}")
  private String allowedMethods;
  @Value("${cors.allowed-headers}")
  private String allowedHeaders;
  @Value("${cors.allow-credentials}")
  private boolean allowCredentials;
  @Value("${cors.max-age}")
  private long maxAge;
  @Value("${app.jwt.login.url}")
  private String loginUrl;

  @Autowired
  public WebSecurityConfig(DataSource dataSource,
      TokenAuthenticationFilter tokenAuthenticationFilter) {
    this.dataSource = dataSource;
    this.tokenAuthenticationFilter = tokenAuthenticationFilter;
  }

  @Bean
  public static PasswordEncoder passwordEncoder() {
    return PasswordEncoderFactories.createDelegatingPasswordEncoder();
  }

  @Bean
  public static AuthenticationManager authenticationManager(
      AuthenticationConfiguration authenticationConfiguration) throws Exception {
    return authenticationConfiguration.getAuthenticationManager();
  }

  @Bean
  public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

    try {

      http.cors(cors -> cors.configurationSource(corsConfigurationSource()))
          .csrf(AbstractHttpConfigurer::disable).headers(
              headers -> headers.frameOptions(FrameOptionsConfig::sameOrigin)) // needed for H2 console
          .authorizeHttpRequests(
              authorize -> authorize.requestMatchers("/h2-console/**").permitAll()
                  .requestMatchers("/error/**").permitAll().requestMatchers("/api/admin/**")
                  .hasAnyAuthority("SYSTEM_ADMIN","NET_ADMIN").requestMatchers("/api/**").authenticated()
                  // swagger
                  .requestMatchers(new AntPathRequestMatcher("/api-docs/**")).permitAll()
                  .requestMatchers(new AntPathRequestMatcher("/swagger-ui/**")).permitAll()
                  // Allow access to the login endpoint
                      .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                      .requestMatchers("/authentication/**").permitAll().anyRequest().authenticated())
          // Add the token authentication filter before the UsernamePasswordAuthenticationFilter
          .addFilterBefore(tokenAuthenticationFilter,
              org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter.class)

          .sessionManagement(
              session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
              // no session creation, we use JWT
          )

          .exceptionHandling(exception -> exception.accessDeniedHandler(
              (request, response, accessDeniedException) -> response.setStatus(
                  HttpStatus.FORBIDDEN.value())).authenticationEntryPoint(
              (request, response, authException) -> response.setStatus(
                  HttpStatus.UNAUTHORIZED.value())));

      return http.build();
    } catch (Exception ex) {
      throw new BeanCreationException("Wrong spring security configuration", ex);
    }
  }

  @Bean
  public CorsConfigurationSource corsConfigurationSource() {
    List<String> originsList = Arrays.stream(allowedOrigins.split(",")).map(String::trim).toList();
    List<String> methodsList = Arrays.stream(allowedMethods.split(",")).map(String::trim).toList();
    List<String> headersList = Arrays.stream(allowedHeaders.split(",")).map(String::trim).toList();

    CorsConfiguration config = new CorsConfiguration();
    config.setAllowedOrigins(originsList);
    config.setAllowedMethods(methodsList);
    config.setAllowedHeaders(headersList);
    config.setAllowCredentials(allowCredentials);
    config.setMaxAge(maxAge);

    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", config);

    CorsConfiguration sseConfig = new CorsConfiguration();
    sseConfig.setAllowedOrigins(originsList);
    sseConfig.setAllowedMethods(List.of("GET"));
    sseConfig.setAllowCredentials(allowCredentials);
    sseConfig.setAllowedHeaders(headersList);
    source.registerCorsConfiguration("/api/stream", sseConfig);

    System.out.println("Spring CORS ALLOWED ORIGINS: " + originsList);
    System.out.println("Spring CORS ALLOWED METHODS: " + methodsList);
    System.out.println("Spring CORS ALLOWED HEADERS: " + headersList);


    return source;
  }

}
