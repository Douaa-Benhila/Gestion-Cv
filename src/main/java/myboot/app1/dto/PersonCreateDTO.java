package myboot.app1.dto;
import jakarta.validation.constraints.*;
import lombok.*;

@Data
@EqualsAndHashCode(callSuper = true)
public class PersonCreateDTO extends PersonDTO {

  @ToString.Exclude
  @NotBlank(message = "le mot de passe est obligatoire")
  @Size(min = 8, max = 72, message = "le mot de passe doit contenir entre 8 et 72 caractères")
  private String password;
}

