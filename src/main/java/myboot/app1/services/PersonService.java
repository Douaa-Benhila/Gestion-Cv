package myboot.app1.services;

import lombok.RequiredArgsConstructor;
import myboot.app1.dao.PersonRepository;
import myboot.app1.model.Person;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.NoSuchElementException;

@RequiredArgsConstructor
@Service
public class PersonService {

  private final PersonRepository personRepository;
  private final PasswordEncoder passwordEncoder;



  public Page<Person> getAll(Pageable pageable){
    return personRepository.findAll(pageable);
  }

  public Person getById(Long id) {
    return personRepository.findById(id)
        .orElseThrow(() -> new NoSuchElementException("Personne non trouvée"));
  }

  // coptation des personnes
  @Transactional
  @PreAuthorize("isAuthenticated()")
  public Person addPerson(Person person){
    if (personRepository.findByMail(person.getMail()).isPresent()) {
      throw new IllegalStateException("Cette personne existe déjà");
    }
    person.setId(null);
    
    person.setPassword(
        passwordEncoder.encode(person.getPassword())
    );
    return personRepository.save(person);
  }

  //modification de mon profil
  @Transactional
  @PreAuthorize("isAuthenticated()")
  public Person updateProfile(Long id,Person changes){
    Person person = checkAccess(id);


    if (!person.getMail().equals(changes.getMail())
        && personRepository.findByMail(changes.getMail()).isPresent()) {
      throw new IllegalStateException("Ce mail est déjà utilisé");
    }

    person.setLastname(changes.getLastname());
    person.setName(changes.getName());
    person.setMail(changes.getMail());
    person.setWebsite(changes.getWebsite());
    person.setBirthDate(changes.getBirthDate());
    return personRepository.save(person);
  }



  @Transactional
  @PreAuthorize("isAuthenticated()")
  public void changePassword(Long id,String oldPassword, String newPassword) {
    Person person = checkAccess(id);

    if (!passwordEncoder.matches(oldPassword, person.getPassword())) {
      throw new IllegalArgumentException("Ancien mot de passe incorrect");
    }
    person.setPassword(passwordEncoder.encode(newPassword));
    personRepository.save(person);
  }


  private Person currentPerson() {
    String mail = SecurityContextHolder.getContext().getAuthentication().getName();
    return personRepository.findByMail(mail)
        .orElseThrow(() -> new NoSuchElementException("Utilisateur inconnu"));
  }


  private Person checkAccess(Long id) {
    Person person = currentPerson();
    if (!person.getId().equals(id)) {
      throw new AccessDeniedException("Ce n'est pas votre profil");
    }
    return person;
  }

  @Transactional
  @PreAuthorize("isAuthenticated()")
  public void deleteMyAccount(Long id) {
    personRepository.delete(checkAccess(id));
  }



  // recherche des personnes
  public Page<Person> searchByLastname(String lastname,Pageable pageable) {
    return personRepository.findByLastnameContainingIgnoreCase(lastname,pageable);
  }

  public Page<Person> searchByName(String name,Pageable pageable) {
    return personRepository.findByNameContainingIgnoreCase(name,pageable);
  }

  public Page<Person> searchByActivityTitle(String title,Pageable pageable) {
    return personRepository.findDistinctByActivitiesTitleContainingIgnoreCase(title,pageable);
  }

  public Page<Person> search(String query, Pageable pageable) {
    return personRepository.search(query, pageable);
}









}
