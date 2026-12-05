package myboot.app1;

import myboot.app1.dao.ActivityRepository;
import myboot.app1.dao.PersonRepository;
import myboot.app1.model.Activity;
import myboot.app1.model.Nature;
import myboot.app1.model.Person;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class TestActivityRepository {

  @Autowired
  private ActivityRepository activityRepository;

  @Autowired
  private PersonRepository personRepository;

  private Activity a;

  @BeforeEach
  public void init() {
    var p = new Person();
    p.setLastname("Benhila");
    p.setName("douaa");
    p.setMail("benhiladouaa25@gmail.com");
    p.setPassword("secret123");
    personRepository.save(p);

    a = new Activity();
    a.setYear(2025);
    a.setNature(Nature.FORMATION);
    a.setTitle("Master IDL");
    a.setPerson(p);
    activityRepository.save(a);
  }

  @Test
  public void testCreate() {
    assertNotNull(a.getId());
  }

  @Test
  public void testRead() {
    var id = a.getId();
    var found = activityRepository.findById(id);

    assertTrue(found.isPresent());
  }

  @Test
  public void testUpdate() {
    a.setTitle("Stage développeur");
    activityRepository.saveAndFlush(a);

    var id = a.getId();
    var found = activityRepository.findById(id).orElseThrow();
    var title = found.getTitle();

    assertEquals("Stage développeur", title);
  }

  @Test
  public void testDelete() {
    activityRepository.delete(a);
    activityRepository.flush();

    var id = a.getId();
    var exists = activityRepository.existsById(id);

    assertFalse(exists);
  }
}