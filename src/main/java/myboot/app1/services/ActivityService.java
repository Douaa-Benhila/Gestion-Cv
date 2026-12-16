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
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RequiredArgsConstructor
@Service
public class ActivityService {
  private final ActivityRepository activityRepository;
  private final PersonRepository personRepository;

  //Consultation d'un cv
  public Page<Activity> getCv(Long personId, Pageable pageable){
    if (!personRepository.existsById(personId)) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Personne non trouvée");
    }

    return activityRepository.findByPersonId(personId, pageable);

  }

  //Ajout d'activités au CV (uniquement personnes connectées, son propre CV)
  //not sure ajouter des tests fonctionnel
  @Transactional
  @PreAuthorize("isAuthenticated()")
  public Activity addActivity(Activity activity){
    var owner = currentPerson();
    activity.setId(null);
    activity.setPerson(owner);
    return activityRepository.save(activity);
  }

  private Person currentPerson() {
    var auth = SecurityContextHolder.getContext().getAuthentication();
    return personRepository.findByMail(auth.getName()).orElseThrow();
  }


  //Modification d'activités du CV (uniquement personnes connectées, son propre CV)
  @Transactional
  @PreAuthorize("isAuthenticated()")
  public Activity updateActivity(Long activityId, Activity activity){
    var existing = findOwnedActivity(activityId);
    existing.setTitle(activity.getTitle());
    existing.setNature(activity.getNature());
    existing.setYear(activity.getYear());
    existing.setDescription(activity.getDescription());
    existing.setWebAdd(activity.getWebAdd());
    return activityRepository.save(existing);
  }

  private Activity findOwnedActivity(Long activityId) {
    var activity = getActivityById(activityId);
    if (!activity.getPerson().getId().equals(currentPerson().getId())) {
      throw new AccessDeniedException("Ce n'est pas votre CV");
    }
    return activity;
  }

  //Suppression d'activités du CV (uniquement personnes connectées, son propre CV)
  @Transactional
  @PreAuthorize("isAuthenticated()")
  public void removeActivity(Long activityId) {
    activityRepository.delete(findOwnedActivity(activityId));
  }

  public Activity getActivityById(Long activityId) {
    return activityRepository.findById(activityId).orElseThrow(
      (() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "activité non trouvée"))
    );
  }

}
