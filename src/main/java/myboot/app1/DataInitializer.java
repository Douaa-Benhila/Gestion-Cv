package myboot.app1;

import myboot.app1.dao.PersonRepository;
import myboot.app1.model.Person;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
@Configuration
public class DataInitializer {
  @Bean
  CommandLineRunner loadData(PersonRepository repo, PasswordEncoder encoder) {
    return args -> {
      if (repo.count() > 0) return;
      for (int i = 1; i <= 30; i++) {
        Person p = new Person();
        p.setLastname("Nom" + letters(i));
        p.setName("Prenom" + letters(i));
        p.setMail("user" + i + "@test.fr");
        p.setBirthDate(LocalDate.of(1990, 1, 1).plusDays(i));
        p.setPassword(encoder.encode("Password1"));
        repo.save(p);
      }
    };
  }

  // les noms ne doivent contenir que des lettres : 1 -> A, 2 -> B, 27 -> AA
  private String letters(int n) {
    StringBuilder sb = new StringBuilder();
    while (n > 0) {
      n--;
      sb.insert(0, (char) ('A' + n % 26));
      n /= 26;
    }
    return sb.toString();
  }
}

