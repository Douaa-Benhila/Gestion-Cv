package myboot.app1.security;

import org.springframework.context.annotation.Profile;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import myboot.app1.dao.PersonRepository;


@Service
@Profile("usejwt")
@RequiredArgsConstructor
public class JwtUserDetails implements UserDetailsService {

	private final PersonRepository personRepository;

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		final var person = personRepository.findByMail(username).orElseThrow(() -> {
			throw new UsernameNotFoundException("User '" + username + "' not found");
		});

		return org.springframework.security.core.userdetails.User
                .withUsername(person.getMail())
                .password(person.getPassword())
                .authorities("USER")
                .accountExpired(false)
                .accountLocked(false)
                .credentialsExpired(false)
                .disabled(false)
                .build();
	}

}
