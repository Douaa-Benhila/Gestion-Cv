package myboot.app1.dao;

import myboot.app1.model.Person;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PersonRepository extends JpaRepository<Person,Long> {
  Page<Person> findByLastnameContainingIgnoreCase(String lastname, Pageable pageable);

  Page<Person> findByNameContainingIgnoreCase(String name, Pageable pageable);

  Page<Person> findDistinctByActivitiesTitleContainingIgnoreCase(String title,Pageable pageable);

  Optional<Person> findByMail(String mail);

  @Query("""
    SELECT DISTINCT p FROM Person p
    LEFT JOIN p.activities a
    WHERE LOWER(p.lastname) LIKE LOWER(CONCAT('%', :q, '%'))
    OR LOWER(p.name) LIKE LOWER(CONCAT('%', :q, '%'))
    OR LOWER(CONCAT(p.name, ' ', p.lastname)) LIKE LOWER(CONCAT('%', :q, '%'))
    OR LOWER(CONCAT(p.lastname, ' ', p.name)) LIKE LOWER(CONCAT('%', :q, '%'))
    OR LOWER(a.title) LIKE LOWER(CONCAT('%', :q, '%'))
    """)
    Page<Person> search(@Param("q") String query, Pageable pageable);

}
