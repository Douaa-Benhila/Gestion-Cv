package cv.app.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import cv.app.dto.PersonCreateDTO;
import cv.app.dto.PersonDTO;
import cv.app.model.Person;
import cv.app.services.PersonService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.modelmapper.ModelMapper;
import cv.app.dto.PasswordDTO;




@RestController
@RequestMapping("/api/person")
@RequiredArgsConstructor

public class PersonRestController {
  private final PersonService personService;
  private final ModelMapper modelMapper = new ModelMapper();



  private PersonDTO toDto(Person person) {
    return modelMapper.map(person, PersonDTO.class);
  }
  @GetMapping
  public Page<PersonDTO> getAll(Pageable pageable) {
    return personService.getAll(pageable).map(this::toDto);
  }
  @GetMapping("/{id}")
  public PersonDTO getOne(@PathVariable Long id) {
    return toDto(personService.getById(id));
  }

  @GetMapping("/search/lastname")
  public Page<PersonDTO> byLastname(@RequestParam String q, Pageable pageable) {
    return personService.searchByLastname(q, pageable).map(this::toDto);
  }
  @GetMapping("/search/name")
  public Page<PersonDTO> byName(@RequestParam String q, Pageable pageable) {
    return personService.searchByName(q, pageable).map(this::toDto);
  }
  @GetMapping("/search/activity")
  public Page<PersonDTO> byActivity(@RequestParam String q, Pageable pageable) {
    return personService.searchByActivityTitle(q, pageable).map(this::toDto);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public PersonDTO create(@Valid @RequestBody PersonCreateDTO dto) {
    Person person = modelMapper.map(dto, Person.class);
    return toDto(personService.addPerson(person));
  }
  @PutMapping("/{id}")
  public PersonDTO update(@PathVariable Long id,@Valid @RequestBody PersonDTO dto) {
    Person changes = modelMapper.map(dto, Person.class);
    return toDto(personService.updateProfile(id,changes));
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    personService.deleteMyAccount(id);
  }

  @GetMapping("/search")
  public Page<PersonDTO> search(
      @RequestParam String q, Pageable pageable) {

      return personService.search(q, pageable).map(this::toDto);
  }

  @PutMapping("/{id}/password")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void changePassword(@PathVariable Long id, @Valid @RequestBody PasswordDTO dto) {

      personService.changePassword(
          id,
          dto.getCurrentPassword(),
          dto.getNewPassword()
      );
  }

}
