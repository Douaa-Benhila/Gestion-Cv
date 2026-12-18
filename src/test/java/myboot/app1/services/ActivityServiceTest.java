package myboot.app1.services;

import myboot.app1.dao.ActivityRepository;
import myboot.app1.dao.PersonRepository;
import myboot.app1.model.Activity;
import myboot.app1.model.Nature;
import myboot.app1.model.Person;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import java.util.NoSuchElementException;

@ExtendWith(MockitoExtension.class)
class ActivityServiceTest {

    @Mock
    private ActivityRepository activityRepository;

    @Mock
    private PersonRepository personRepository;

    @InjectMocks
    private ActivityService activityService;

    private Person person;
    private Activity activity;

    @BeforeEach
    void setUp() {
        person = new Person();
        person.setId(1L);
        person.setMail("test@example.com");

        activity = new Activity();
        activity.setId(1L);
        activity.setTitle("Master IDL       ");
        activity.setYear(2025);
        activity.setNature(Nature.FORMATION);
        activity.setPerson(person);

    }

    private void authenticate() {
        var auth = new UsernamePasswordAuthenticationToken(
            person.getMail(), null, List.of()
        );

        SecurityContextHolder.getContext().setAuthentication(auth);

        when(personRepository.findByMail(person.getMail()))
            .thenReturn(Optional.of(person));
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private void activityBelongsToSomeoneElse() {
        Person other = new Person();
        other.setId(2L);
        activity.setPerson(other);
    }
    @Test
    void testGetActivity() {
        when(activityRepository.findById(1L))
            .thenReturn(Optional.of(activity));

        assertSame(activity, activityService.getActivityById(1L));
    }

    @Test
    void testGetActivityNotFound() {
        when(activityRepository.findById(2L)).thenReturn(Optional.empty());
        var e = assertThrows(NoSuchElementException.class,
            () -> activityService.getActivityById(2L));
        assertEquals("Activité non trouvée", e.getMessage());
    }

    @Test
    void testGetCv() {
        var pageable = PageRequest.of(0, 5);

        when(personRepository.existsById(1L)).thenReturn(true);

        when(activityRepository.findByPersonId(1L, pageable))
            .thenReturn(new PageImpl<>(List.of(activity), pageable, 1));

        var result = activityService.getCv(1L, pageable);

        assertEquals(1, result.getTotalElements());
        assertSame(activity, result.getContent().get(0));
    }

    @Test
    void testGetCvPersonNotFound() {
        var pageable = PageRequest.of(0, 5);
        when(personRepository.existsById(2L)).thenReturn(false);
        var e = assertThrows(NoSuchElementException.class,
            () -> activityService.getCv(2L, pageable));
        assertEquals("Personne non trouvée", e.getMessage());
        verify(activityRepository, never()).findByPersonId(any(), any());
    }

    @Test
    void testAddActivity() {
        authenticate();
        Activity newActivity = new Activity();
        newActivity.setId(55L);                      // doit être remis à null
        newActivity.setTitle("Stage");
        when(activityRepository.save(newActivity)).thenReturn(newActivity);
        var result = activityService.addActivity(1L, newActivity);
        assertSame(person, result.getPerson());      // rattachée à moi
        assertNull(result.getId());
        verify(activityRepository).save(newActivity);
    }
    @Test
    void testAddActivityForbidden() {
        authenticate();
        var e = assertThrows(AccessDeniedException.class,
            () -> activityService.addActivity(2L, new Activity()));   // 2L n'est pas moi
        assertEquals("Ce n'est pas votre CV", e.getMessage());
        verify(activityRepository, never()).save(any(Activity.class));
    }


    @Test
    void testUpdateActivity() {
        authenticate();

        Activity updated = new Activity();
        updated.setTitle("New title");

        when(activityRepository.findById(1L))
            .thenReturn(Optional.of(activity));

        when(activityRepository.save(activity)).thenReturn(activity);

        var result = activityService.updateActivity(1L, updated);

        assertEquals("New title", result.getTitle());
    }

    @Test
    void testUpdateActivityForbidden() {
        authenticate();

        Person other = new Person();
        other.setId(2L);
        activity.setPerson(other);

        when(activityRepository.findById(1L))
            .thenReturn(Optional.of(activity));

        assertThrows(AccessDeniedException.class,
            () -> activityService.updateActivity(1L, activity));

        verify(activityRepository, never()).save(any(Activity.class));
    }

    @Test
    void testRemoveActivity() {
        authenticate();

        when(activityRepository.findById(1L))
            .thenReturn(Optional.of(activity));

        activityService.removeActivity(1L);

        verify(activityRepository).delete(activity);
    }

    @Test
    void testRemoveActivityForbidden() {
        authenticate();

        Person other = new Person();
        other.setId(2L);
        activity.setPerson(other);

        when(activityRepository.findById(1L))
            .thenReturn(Optional.of(activity));

        assertThrows(AccessDeniedException.class,
            () -> activityService.removeActivity(1L));

        verify(activityRepository, never()).delete(any(Activity.class));
    }
}