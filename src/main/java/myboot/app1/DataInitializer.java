package myboot.app1;

import myboot.app1.dao.PersonRepository;
import myboot.app1.model.Person;
import myboot.app1.model.Activity;
import myboot.app1.model.Nature;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Configuration
@Profile("seed")
public class DataInitializer {

    @Bean
    CommandLineRunner loadData(
            PersonRepository repo,
            PasswordEncoder encoder,
            @Value("${app.seed.count:100000}") int count) {

        return args -> {

            if (repo.findByMail("user1@test.fr").isPresent()) {
                return;
            }

            String password = encoder.encode("Password1");

            List<Person> persons = new ArrayList<>();

            String[] firstnames = {
                "Mohammed", "Adam", "Lucas", "Thomas", "Yassine",
                "Sarah", "Emma", "Lina", "Inès", "Jade",
                "Amine", "Hugo", "Sofia", "Nadia", "Antoine",
                "Chloé", "Mehdi", "Louis", "Leila", "Camille"
            };

            String[] lastnames = {
                "Martin", "Bernard", "Laurent", "Dupont", "Petit",
                "Benali", "Alaoui", "Mansouri", "Moreau", "Robert",
                "Richard", "Diallo", "Dubois", "Haddad", "Lopez",
                "Garcia", "Leroy", "Roux", "Saidi", "Simon"
            };

            Random random = new Random();

            for (int i = 1; i <= count; i++) {

                Person p = new Person();

                p.setName(firstnames[random.nextInt(firstnames.length)]);
                p.setLastname(lastnames[random.nextInt(lastnames.length)]);
                p.setMail("user" + i + "@test.fr");

                p.setBirthDate(
                    LocalDate.of(1990, 1, 1).plusDays(i % 7000)
                );

                p.setPassword(password);

                int numberOfActivities = 5 + random.nextInt(6);

                for (int j = 0; j < numberOfActivities; j++) {

                    Activity activity = new Activity();

                    Nature nature = Nature.values()[random.nextInt(Nature.values().length)];

                    String[] titles = switch (nature) {
                        case FORMATION -> new String[] {
                            "Licence Informatique",
                            "Master Informatique",
                            "Formation Java",
                            "Formation en cybersécurité"
                        };

                        case EXPERIENCE_PROFESSIONNELLE -> new String[] {
                            "Développeur Web",
                            "Développeur Full Stack",
                            "Stage en informatique",
                            "Ingénieur logiciel"
                        };

                        case PROJETS -> new String[] {
                            "Application de gestion des CV",
                            "Application mobile",
                            "Développement d'une API REST",
                            "Plateforme de commerce électronique"
                        };

                        default -> new String[] {
                            "Bénévolat associatif",
                            "Participation à un hackathon",
                            "Participation à une conférence"
                        };
                    };

                    activity.setTitle(titles[random.nextInt(titles.length)]);
                    activity.setNature(nature);
                    activity.setYear(2020 + random.nextInt(7));
                    activity.setPerson(p);

                    p.getActivities().add(activity);
                }

                persons.add(p);

                if (persons.size() == 1000) {
                    repo.saveAll(persons);
                    persons.clear();
                }
            }

            if (!persons.isEmpty()) {
                repo.saveAll(persons);
            }

            System.out.println(count + " CV initialisés");
        };
    }
}