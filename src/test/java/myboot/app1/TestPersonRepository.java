package myboot.app1;

import myboot.app1.dao.PersonRepository;
import myboot.app1.model.Person;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class TestPersonRepository {
  @Autowired
  private PersonRepository personRepository;

  private Person p;

  @BeforeEach
  public void init() {
    p = new Person();
    p.setLastname("Benhila");
    p.setName("douaa");
    p.setMail("benhiladouaa25@gmail.com");
    p.setPassword("secret123");
    personRepository.save(p);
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






}
