package myboot.app1.security;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;

import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import myboot.app1.dao.PersonRepository;
import myboot.app1.model.Person;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@Profile("usejwt")
@RequiredArgsConstructor
public class JwtWebSecurityConfig {

    private final JwtProvider jwtTokenProvider;
	private final PersonRepository personRepository;


	@PostConstruct
	public void init() {
		if (personRepository.findByMail("test@gmail.com").isEmpty()) {

			Person person = new Person();

			person.setName("Mohammed");
			person.setLastname("Td");
			person.setMail("test@gmail.com");
			person.setPassword(passwordEncoder().encode("1234"));

			personRepository.save(person);
		}
	}

    // Configuration CORS
    @Bean
    CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(List.of("*"));
        configuration.setAllowedMethods(List.of("*"));
        configuration.setAllowedHeaders(List.of("*"));

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }

    // Configuration de la sécurité
    @Bean
    SecurityFilterChain filterChain(HttpSecurity http)
            throws Exception {

        // Désactiver CSRF pour cette API JWT Bearer
        http.csrf(config -> config.disable());

        // Ne pas utiliser de session HTTP
        http.sessionManagement(config -> {
            config.sessionCreationPolicy(
                SessionCreationPolicy.STATELESS
            );
        });

        http.cors(Customizer.withDefaults());

        // Autorisations des endpoints
        http.authorizeHttpRequests(config -> {

            config.requestMatchers("/error")
                .permitAll();

            config.requestMatchers("/frontend/**")
                .permitAll();

            // Connexion accessible à tous
            config.requestMatchers("/auth/login")
                    .permitAll();

            // Autres endpoints d'authentification protégés
            config.requestMatchers("/auth/**")
                    .authenticated();

            config.requestMatchers(
                HttpMethod.GET, "/api/activity/**"
            ).permitAll();

            config.requestMatchers(
                HttpMethod.GET,
                "/api/person",
                "/api/person/**",
                "/api/activity/**"
            ).permitAll();

            config.requestMatchers(HttpMethod.GET, "/api/activity/me").authenticated();

            // Consultation publique des personnes et CV
            config.requestMatchers(
                HttpMethod.GET,
                "/api/person/**",
                "/api/activity/**"
            ).permitAll();

            // Autres opérations protégées
            config.anyRequest().authenticated();
        });

        // Retourner 401 si l'utilisateur n'est pas authentifié
        http.exceptionHandling(config -> {
            config.authenticationEntryPoint(
                new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)
            );
        });

        // Mise en place du filtre JWT
        JwtFilter customFilter = new JwtFilter(jwtTokenProvider);

        http.addFilterBefore(
            customFilter,
            UsernamePasswordAuthenticationFilter.class
        );

        return http.build();
    }

    // Gestionnaire d'authentification
    @Bean
    public AuthenticationManager myAuthenticationManager(
            PasswordEncoder encoder,
            UserDetailsService userDetailsService) {

        var authProvider =
                new DaoAuthenticationProvider(userDetailsService);

        authProvider.setPasswordEncoder(encoder);

        return new ProviderManager(authProvider);
    }

    // Hachage des mots de passe
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }
}