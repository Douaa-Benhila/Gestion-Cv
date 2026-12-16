package myboot.app1.services;

import lombok.RequiredArgsConstructor;
import myboot.app1.dao.ActivityRepository;
import myboot.app1.dao.PersonRepository;
import myboot.app1.model.Activity;
import myboot.app1.model.Person;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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

  // Consultation d'un CV
  public Page<Activity> getCv(Long personId, Pageable pageable) {
    if (!personRepository.existsById(personId)) {
      throw new NoSuchElementException("Personne non trouvée");
    }

    return activityRepository.findByPersonId(personId, pageable);
  }

  // Consultation de mon CV
  @PreAuthorize("isAuthenticated()")
  public Page<Activity> getMyCv(Pageable pageable) {
    return activityRepository.findByPersonId(
        currentPerson().getId(), pageable
    );
  }

  // Ajout d'une activité à son propre CV
  @Transactional
  @PreAuthorize("isAuthenticated()")
  public Activity addActivity(Long personId, Activity activity) {
    Person person = checkPersonAccess(personId);
    activity.setId(null);
    activity.setPerson(person);

    return activityRepository.save(activity);
  }

  // Modification d'une activité
  @Transactional
  @PreAuthorize("isAuthenticated()")
  public Activity updateActivity(Long activityId, Activity changes) {
    Activity activity = checkAccess(activityId);

    activity.setTitle(changes.getTitle());
    activity.setNature(changes.getNature());
    activity.setYear(changes.getYear());
    activity.setDescription(changes.getDescription());
    activity.setWebAdd(changes.getWebAdd());

    return activityRepository.save(activity);
  }

  // Suppression d'une activité
  @Transactional
  @PreAuthorize("isAuthenticated()")
  public void removeActivity(Long activityId) {
    activityRepository.delete(checkAccess(activityId));
  }

  public Activity getActivityById(Long activityId) {
    return activityRepository.findById(activityId)
        .orElseThrow(() -> new NoSuchElementException("Activité non trouvée"));
  }

  private Person currentPerson() {
    String mail = SecurityContextHolder.getContext()
        .getAuthentication().getName();

    return personRepository.findByMail(mail)
        .orElseThrow(() -> new NoSuchElementException("Utilisateur inconnu"));
  }

  private Person checkPersonAccess(Long personId) {
    Person person = currentPerson();

    if (!person.getId().equals(personId)) {
      throw new AccessDeniedException("Ce n'est pas votre CV");
    }

    return person;
  }

  private Activity checkAccess(Long activityId) {
    Activity activity = getActivityById(activityId);

    checkPersonAccess(activity.getPerson().getId());

    return activity;
  }
}