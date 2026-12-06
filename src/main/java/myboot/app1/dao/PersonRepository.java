package myboot.app1.dao;

import myboot.app1.model.Person;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PersonRepository extends JpaRepository<Person,Long> {
  List<Person> findByLastnameContaining(String lastname);

  List<Person> findByNameContaining(String name);

  List<Person> findDistinctByActivitiesTitleContaining(String title);

  Optional<Person> findByMail(String mail);

}
