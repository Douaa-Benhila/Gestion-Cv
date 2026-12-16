package myboot.app1.dao;

import myboot.app1.model.Person;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PersonRepository extends JpaRepository<Person,Long> {
  Page<Person> findByLastnameContainingIgnoreCase(String lastname, Pageable pageable);

  Page<Person> findByNameContainingIgnoreCase(String name, Pageable pageable);

  Page<Person> findDistinctByActivitiesTitleContainingIgnoreCase(String title,Pageable pageable);

  Optional<Person> findByMail(String mail);

}
