package myboot.app1.services;

import lombok.RequiredArgsConstructor;
import myboot.app1.dao.PersonRepository;
import myboot.app1.model.Person;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

@RequiredArgsConstructor
@Service
public class PersonService {

  private final PersonRepository personRepository;
  private final PasswordEncoder passwordEncoder;


  public Page<Person> getAll(Pageable pageable){
    return personRepository.findAll(pageable);
  }


  // coptation des personnes
  @Transactional
  @PreAuthorize("isAuthenticated()")
  public Person addPerson(Person person){
    person.setId(null);
    
    person.setPassword(
        passwordEncoder.encode(person.getPassword())
    );
    return personRepository.save(person);
  }

  //modification de mon profil
  @Transactional
  @PreAuthorize("isAuthenticated()")
  public Person UpdatePersonProfile(Person person){
    var existing = personRepository.findById(person.getId()).orElseThrow();
    checkProfileAccess(existing);
    existing.setLastname(person.getLastname());
    existing.setName(person.getName());
    existing.setMail(person.getMail());
    existing.setWebsite(person.getWebsite());
    existing.setBirthDate(person.getBirthDate());
    return personRepository.save(existing);
  }

  private void checkProfileAccess(Person owner) {
    var auth = SecurityContextHolder.getContext().getAuthentication();

    if (!owner.getMail().equals(auth.getName())) {
      throw new AccessDeniedException("Ce n'est pas votre profil");
    }
  }

  // recherche des personnes
  public List<Person> searchByLastname(String lastname) {
    return personRepository.findByLastnameContaining(lastname);
  }

  public List<Person> searchByName(String name) {
    return personRepository.findByNameContaining(name);
  }

  public List<Person> searchByActivityTitle(String title) {
    return personRepository.findDistinctByActivitiesTitleContaining(title);
  }









}
