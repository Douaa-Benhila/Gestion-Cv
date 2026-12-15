package myboot.app1.web;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import myboot.app1.dto.PersonDTO;
import myboot.app1.model.Person;
import myboot.app1.services.PersonService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.modelmapper.ModelMapper;


import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/person")
@RequiredArgsConstructor

public class PersonRestController {
  private final PersonService personService;
  private final ModelMapper modelMapper = new ModelMapper();



  @GetMapping("")
  public Page<PersonDTO> getPersons(Pageable pageable) {
    return personService.getAll(pageable)
        .map(person -> modelMapper.map(person, PersonDTO.class));
  }

}
