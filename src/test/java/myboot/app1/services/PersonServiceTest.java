package myboot.app1.services;

import myboot.app1.dao.PersonRepository;
import myboot.app1.model.Person;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {PersonService.class, PersonServiceTest.SecurityConfig.class})
class PersonServiceTest {
  @Configuration
  @EnableMethodSecurity
  static class SecurityConfig {
  }

  @MockitoBean
  private PersonRepository personRepository;

  @MockitoBean
  private PasswordEncoder passwordEncoder;

  @Autowired
  private PersonService personService;

  private Person person;
  private final Pageable pageable = PageRequest.of(0, 10);

  @BeforeEach
  void setUp() {
    person = new Person();
    person.setId(1L);
    person.setLastname("Benhila");
    person.setName("douaa");
    person.setMail("benhiladouaa25@example.com");
    person.setPassword("1234");

    when(personRepository.findByMail("benhiladouaa25@example.com")).thenReturn(Optional.of(person));
  }


  @Test
  void testGetAll() {
    var page = new PageImpl<>(List.of(person), pageable, 1);
    when(personRepository.findAll(pageable)).thenReturn(page);

    var result = personService.getAll(pageable);

    assertEquals(1, result.getTotalElements());
    assertSame(person, result.getContent().get(0));
  }

  @Test
  void testGetById() {
    when(personRepository.findById(1L)).thenReturn(Optional.of(person));

    assertSame(person, personService.getById(1L));
  }

  @Test
  void testGetByIdNotFound() {
    when(personRepository.findById(2L)).thenReturn(Optional.empty());

    var e = assertThrows(NoSuchElementException.class,
        () -> personService.getById(2L));

    assertEquals("Personne non trouvée", e.getMessage());
  }


  @Test
  @WithMockUser(username = "benhiladouaa25@example.com")
  void testAddPerson() {
    Person newPerson = new Person();
    newPerson.setId(99L);
    newPerson.setMail("nouveau@example.com");
    newPerson.setPassword("toto");

    when(personRepository.findByMail("nouveau@example.com")).thenReturn(Optional.empty());
    when(passwordEncoder.encode("toto")).thenReturn("hashed");
    when(personRepository.save(newPerson)).thenReturn(newPerson);

    var result = personService.addPerson(newPerson);

    assertNull(result.getId());
    assertEquals("hashed", result.getPassword());
    verify(personRepository).save(newPerson);
  }

  @Test
  @WithMockUser(username = "benhiladouaa25@example.com")
  void testAddPersonAlreadyExists() {
    Person newPerson = new Person();
    newPerson.setMail("benhiladouaa25@example.com");
    newPerson.setPassword("toto");

    var e = assertThrows(IllegalStateException.class,
        () -> personService.addPerson(newPerson));

    assertEquals("Cette personne existe déjà", e.getMessage());
    verify(personRepository, never()).save(any(Person.class));
  }

  @Test
  @WithAnonymousUser
  void testAddPersonNotAuthenticated() {
    assertThrows(AccessDeniedException.class,
        () -> personService.addPerson(new Person()));

    verify(personRepository, never()).save(any(Person.class));
  }


  @Test
  @WithMockUser(username = "benhiladouaa25@example.com")
  void testUpdateProfile() {
    Person changes = new Person();
    changes.setLastname("BD");
    changes.setName("angela");
    changes.setMail("benhiladouaa25@example.com");
    changes.setWebsite("https://dodod.fr");

    when(personRepository.save(person)).thenReturn(person);

    var result = personService.updateProfile(1L, changes);

    assertEquals("BD", result.getLastname());
    assertEquals("angela", result.getName());
    assertEquals("https://dodod.fr", result.getWebsite());
    assertEquals("1234", result.getPassword());
  }

  @Test
  @WithMockUser(username = "benhiladouaa25@example.com")
  void testUpdateProfileNewFreeMail() {
    Person changes = new Person();
    changes.setLastname("michelle");
    changes.setName("michael");
    changes.setMail("libre@example.com");

    when(personRepository.findByMail("libre@example.com")).thenReturn(Optional.empty());
    when(personRepository.save(person)).thenReturn(person);

    var result = personService.updateProfile(1L, changes);

    assertEquals("libre@example.com", result.getMail());
  }

  @Test
  @WithMockUser(username = "benhiladouaa25@example.com")
  void testUpdateProfileMailAlreadyUsed() {
    Person changes = new Person();
    changes.setMail("pris@example.com");

    when(personRepository.findByMail("pris@example.com")).thenReturn(Optional.of(new Person()));

    var e = assertThrows(IllegalStateException.class,
        () -> personService.updateProfile(1L, changes));

    assertEquals("Ce mail est déjà utilisé", e.getMessage());
    verify(personRepository, never()).save(any(Person.class));
  }

  @Test
  @WithMockUser(username = "benhiladouaa25@example.com")
  void testUpdateProfileForbidden() {
    var e = assertThrows(AccessDeniedException.class,
        () -> personService.updateProfile(2L, new Person()));

    assertEquals("Ce n'est pas votre profil", e.getMessage());
    verify(personRepository, never()).save(any(Person.class));
  }

  @Test
  @WithAnonymousUser
  void testUpdateProfileNotAuthenticated() {
    assertThrows(AccessDeniedException.class,
        () -> personService.updateProfile(1L, new Person()));
  }


  @Test
  @WithMockUser(username = "benhiladouaa25@example.com")
  void testChangePassword() {
    when(passwordEncoder.matches("1234", "1234")).thenReturn(true);
    when(passwordEncoder.encode("0000")).thenReturn("hashedNew");

    personService.changePassword(1L, "1234", "0000");

    assertEquals("hashedNew", person.getPassword());
    verify(personRepository).save(person);
  }

  @Test
  @WithMockUser(username = "benhiladouaa25@example.com")
  void testChangePasswordWrongOldPassword() {
    when(passwordEncoder.matches("5555", "1234")).thenReturn(false);

    var e = assertThrows(IllegalArgumentException.class,
        () -> personService.changePassword(1L, "5555", "4444"));

    assertEquals("Ancien mot de passe incorrect", e.getMessage());
    assertEquals("1234", person.getPassword());
    verify(personRepository, never()).save(any(Person.class));
  }

  @Test
  @WithMockUser(username = "benhiladouaa25@example.com")
  void testChangePasswordForbidden() {
    assertThrows(AccessDeniedException.class,
        () -> personService.changePassword(2L, "55", "444"));

    verify(personRepository, never()).save(any(Person.class));
  }


  @Test
  @WithMockUser(username = "benhiladouaa25@example.com")
  void testDeleteMyAccount() {
    personService.deleteMyAccount(1L);

    verify(personRepository).delete(person);
  }

  @Test
  @WithMockUser(username = "benhiladouaa25@example.com")
  void testDeleteMyAccountForbidden() {
    assertThrows(AccessDeniedException.class,
        () -> personService.deleteMyAccount(2L));

    verify(personRepository, never()).delete(any(Person.class));
  }

  @Test
  @WithMockUser(username = "inconnu@example.com")
  void testDeleteMyAccountUnknownUser() {
    when(personRepository.findByMail("inconnu@example.com")).thenReturn(Optional.empty());

    var e = assertThrows(NoSuchElementException.class,
        () -> personService.deleteMyAccount(1L));

    assertEquals("Utilisateur inconnu", e.getMessage());
  }

  @Test
  @WithAnonymousUser
  void testDeleteMyAccountNotAuthenticated() {
    assertThrows(AccessDeniedException.class,
        () -> personService.deleteMyAccount(1L));

    verify(personRepository, never()).delete(any(Person.class));
  }


  @Test
  void testSearchByLastname() {
    Page<Person> page = new PageImpl<>(List.of(person), pageable, 1);
    when(personRepository.findByLastnameContainingIgnoreCase("benh", pageable)).thenReturn(page);

    assertSame(page, personService.searchByLastname("benh", pageable));
  }

  @Test
  void testSearchByName() {
    Page<Person> page = new PageImpl<>(List.of(person), pageable, 1);
    when(personRepository.findByNameContainingIgnoreCase("dou", pageable)).thenReturn(page);

    assertSame(page, personService.searchByName("dou", pageable));
  }

  @Test
  void testSearchByActivityTitle() {
    Page<Person> page = new PageImpl<>(List.of(person), pageable, 1);
    when(personRepository.findDistinctByActivitiesTitleContainingIgnoreCase("master", pageable))
        .thenReturn(page);

    assertSame(page, personService.searchByActivityTitle("master", pageable));
  }

  @Test
  void testSearch() {
    Page<Person> page = new PageImpl<>(List.of(person), pageable, 1);
    when(personRepository.search("benhila", pageable)).thenReturn(page);

    assertSame(page, personService.search("benhila", pageable));
  }
}
