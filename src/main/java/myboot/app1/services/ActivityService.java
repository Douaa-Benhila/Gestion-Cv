package myboot.app1.services;

import lombok.RequiredArgsConstructor;
import myboot.app1.dao.ActivityRepository;
import myboot.app1.dao.PersonRepository;
import myboot.app1.model.Activity;
import myboot.app1.model.Person;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

@RequiredArgsConstructor
@Service
public class ActivityService {
  private final ActivityRepository activityRepository;
  private final PersonRepository personRepository;

  //Consultation d'un cv
  public Page<Activity> getCv(Long personId, Pageable pageable){
    if (!personRepository.existsById(personId)) {
      throw new NoSuchElementException("Personne non trouvée");
    }

    return activityRepository.findByPersonId(personId, pageable);

  }

  //Ajout d'activités au CV (uniquement personnes connectées, son propre CV)
  //not sure ajouter des tests fonctionnel
  @Transactional
  @PreAuthorize("isAuthenticated()")
  public Activity addActivity(Long personId, Activity activity){
    Person person = checkPersonAccess(personId);
    activity.setId(null);
    activity.setPerson(person);
    return activityRepository.save(activity);
  }


  //Modification d'activités du CV (uniquement personnes connectées, son propre CV)
  @Transactional
  @PreAuthorize("isAuthenticated()")
  public Activity updateActivity(Long activityId, Activity changes){
    Activity activity = checkAccess(activityId);
    activity.setTitle(changes.getTitle());
    activity.setNature(changes.getNature());
    activity.setYear(changes.getYear());
    activity.setDescription(changes.getDescription());
    activity.setWebAdd(changes.getWebAdd());
    return activityRepository.save(activity );
  }


  //Suppression d'activités du CV (uniquement personnes connectées, son propre CV)
  @Transactional
  @PreAuthorize("isAuthenticated()")
  public void removeActivity(Long activityId) {
    activityRepository.delete(checkAccess(activityId));
  }



  public Activity getActivityById(Long activityId) {
    return activityRepository.findById(activityId).orElseThrow(
      (() -> new NoSuchElementException("activité non trouvée"))
    );
  }

  private Person currentPerson() {
    String mail = SecurityContextHolder.getContext().getAuthentication().getName();
    return personRepository.findByMail(mail)
        .orElseThrow(() -> new NoSuchElementException("Utilisateur inconnu"));
  }
  private Person checkPersonAccess(Long personId) {
    Person person = currentPerson();
    if (!person.getId().equals(personId)) {
      throw new AccessDeniedException("Ce n'est pas votre CV"); // 403
    }
    return person;
  }
  private Activity checkAccess(Long activityId) {
    Activity activity = getActivityById(activityId);
    checkPersonAccess(activity.getPerson().getId());
    return activity;
  }
}
