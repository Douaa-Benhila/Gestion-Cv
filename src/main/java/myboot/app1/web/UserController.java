package myboot.app1.web;

import java.security.Principal;
import java.util.List;

import lombok.RequiredArgsConstructor;
import myboot.app1.dto.UserDTO;
import myboot.app1.security.JwtUserService;

import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@Profile("usejwt")
@RequiredArgsConstructor
public class UserController {

    private final JwtUserService userService;

    @PostMapping("/login")
    public String login(
            @RequestParam String username,
            @RequestParam String password) {

        return userService.login(username, password);
    }

    @GetMapping("/me")
    public ResponseEntity<UserDTO> whoami(Principal user) {

        var userDto = userService.search(user.getName())
                .map(person -> new UserDTO(
                        person.getId(),
                        person.getMail(),
                        List.of("USER")
                ));

        return ResponseEntity.of(userDto);
    }

    @GetMapping("/refresh")
    public String refresh(Principal user) {
        return userService.refresh(user.getName());
    }
}