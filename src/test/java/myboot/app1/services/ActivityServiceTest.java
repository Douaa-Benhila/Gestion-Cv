package myboot.app1.services;

import myboot.app1.dao.ActivityRepository;
import myboot.app1.dao.PersonRepository;
import myboot.app1.model.Activity;
import myboot.app1.model.Person;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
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

    @Test
    void testGetActivity() {
        when(activityRepository.findById(1L))
            .thenReturn(Optional.of(activity));

        assertSame(activity, activityService.getActivityById(1L));
    }

    // @Test
    // void testActivityNotFound() {
    //     when(activityRepository.findById(2L))
    //         .thenReturn(Optional.empty());

    //     assertThrows(NoSuchElementException.class,
    //     () -> activityService.getActivityById(2L));

    //     assertEquals(HttpStatus.NOT_FOUND, e.getStatusCode());
    // }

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

    // @Test
    // void testPersonNotFound() {
    //     when(personRepository.existsById(2L)).thenReturn(false);

    //     assertThrows(NoSuchElementException.class,
    //     () -> activityService.getCv(2L, PageRequest.of(0, 5)));
    // }

    @Test
    void testAddActivity() {
        authenticate();

        activity.setPerson(null);

        when(activityRepository.save(activity)).thenReturn(activity);

        var result = activityService.addActivity(person.getId(), activity);

        assertSame(person, result.getPerson());
        assertNull(result.getId());

        verify(activityRepository).save(activity);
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