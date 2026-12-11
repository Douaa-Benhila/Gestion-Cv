package myboot.app1.security;

import java.util.Optional;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import myboot.app1.dao.PersonRepository;
import myboot.app1.model.Person;

@Service
@Profile("usejwt")
@RequiredArgsConstructor
public class JwtUserService {

	private final Log logger = LogFactory.getLog(getClass());

	private final PersonRepository personRepository;

	private final PasswordEncoder passwordEncoder;

	private final JwtProvider jwtTokenProvider;

	private final AuthenticationManager authenticationManager;

	public String login(String username, String password) {
        try {
            authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    username, password
                )
            );

            var person = personRepository.findByMail(username)
                    .orElseThrow(() ->
                        new JwtException("User not found")
                    );

            return jwtTokenProvider.createToken(person);

        } catch (AuthenticationException e) {
            throw new JwtException(
                "Invalid username/password supplied"
            );
        }
    }

    public Optional<Person> search(String username) {
        return personRepository.findByMail(username);
    }

    public String refresh(String username) {
        var person = personRepository.findByMail(username)
                .orElseThrow(() ->
                    new JwtException("User not found")
                );

        return jwtTokenProvider.createToken(person);
    }

}
