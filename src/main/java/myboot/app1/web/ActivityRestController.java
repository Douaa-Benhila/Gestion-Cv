package myboot.app1.web;

import org.modelmapper.ModelMapper;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import myboot.app1.dto.ActivityDTO;
import myboot.app1.model.Activity;
import myboot.app1.services.ActivityService;

@RequestMapping("/api/activity")
@RequiredArgsConstructor
@RestController

public class ActivityRestController {

    private final ActivityService activityService;
    private final ModelMapper modelMapper = new ModelMapper();

    private ActivityDTO toDto(Activity activity) {
        return modelMapper.map(activity, ActivityDTO.class);
    }

    @GetMapping("/person/{personId}")
    public Page<ActivityDTO> getActivitiesByPersonId(@PathVariable Long personId, Pageable pageable) {
        return activityService.getCv(personId, pageable).map(this::toDto);
    }


    @PostMapping("/person/{personId}")
    @ResponseStatus(HttpStatus.CREATED)
    public ActivityDTO addActivity(@PathVariable Long personId,@Valid @RequestBody ActivityDTO dto) {
        Activity activity = modelMapper.map(dto, Activity.class);
        return toDto(activityService.addActivity(personId, activity));
    }

    @PutMapping ("/{activityId}")
    public ActivityDTO updateActivity(@PathVariable Long activityId,@Valid @RequestBody ActivityDTO activityDTO) {
        Activity changes = modelMapper.map(activityDTO, Activity.class);
        return toDto(activityService.updateActivity(activityId, changes));
    }

    @DeleteMapping("/{activityId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteActivity(@PathVariable Long activityId) {
        activityService.removeActivity(activityId);
    }

    @GetMapping("/{activityId}")
    public ActivityDTO getActivity(@PathVariable Long activityId) {
        return modelMapper.map(activityService.getActivityById(activityId), ActivityDTO.class);
    }

    @GetMapping("/me")
    public Page<ActivityDTO> getMyCv(Pageable pageable) {
        return activityService.getMyCv(pageable).map(activity -> modelMapper.map(activity, ActivityDTO.class));
    }
}

