package myboot.app1;

import myboot.app1.dao.PersonRepository;
import myboot.app1.model.Activity;
import myboot.app1.model.Nature;
import myboot.app1.model.Person;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = "spring.profiles.active=usejwt")
@Transactional
public class TestPersonRepository {
  @Autowired
  private PersonRepository personRepository;

  private Person p;

  private final Pageable page = PageRequest.of(0, 10);


  @BeforeEach
  public void init() {
    p = new Person();
    p.setLastname("Benhila");
    p.setName("douaa");
    p.setMail("benhiladouaa25@gmail.com");
    p.setPassword("secret123");
    Activity a = new Activity();
    a.setYear(2025);
    a.setNature(Nature.FORMATION);
    a.setTitle("Master IDL");
    a.setPerson(p);
    p.getActivities().add(a);
    personRepository.saveAndFlush(p);
  }

  @Test
  public void testCreatePerson() {
    assertNotNull(p.getId());
  }

  @Test
  public void testReadPerson() {
    assertTrue(personRepository.findById(p.getId()).isPresent());

  }

  @Test
  public void testUpdatePerson() {
    p.setMail("benhiladouaa1@gmail.com");
    personRepository.saveAndFlush(p);
    assertEquals("benhiladouaa1@gmail.com", personRepository.findById(p.getId()).get().getMail());
  }

  @Test
  public void testDeletePerson() {
    personRepository.delete(p);
    assertFalse(personRepository.existsById(p.getId()));
  }


  @Test
  public void testFindByLastname() {
    Page<Person> result = personRepository.findByLastnameContainingIgnoreCase("ben", page);

    assertEquals(1, result.getTotalElements());
    assertEquals("Benhila", result.getContent().get(0).getLastname());
  }

  @Test
  public void testFindByLastnameIgnoreCase() {
    assertEquals(1, personRepository.findByLastnameContainingIgnoreCase("BENHILA", page).getTotalElements());
  }

  @Test
  public void testFindByLastnameNoResult() {
    assertTrue(personRepository.findByLastnameContainingIgnoreCase("toujad", page).isEmpty());
  }


  @Test
  public void testFindByName() {
    Page<Person> result = personRepository.findByNameContainingIgnoreCase("dou", page);

    assertEquals(1, result.getTotalElements());
  }

  @Test
  public void testFindByNameNoResult() {
    assertTrue(personRepository.findByNameContainingIgnoreCase("alexandre", page).isEmpty());
  }


  @Test
  public void testFindByActivityTitle() {
    Page<Person> result =
        personRepository.findDistinctByActivitiesTitleContainingIgnoreCase("master", page);

    assertEquals(1, result.getTotalElements());
  }

  @Test
  public void testFindByActivityTitleNoResult() {
    assertTrue(personRepository
        .findDistinctByActivitiesTitleContainingIgnoreCase("licence", page).isEmpty());
  }
}
