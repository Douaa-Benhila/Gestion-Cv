package myboot.app1.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.validator.constraints.URL;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;


@Data
@NoArgsConstructor
@AllArgsConstructor
// je crée un dto pour eviter a exposer tous mes donner à l api
// ca evite aussi le sprobleme des boucles
public class PersonDTO {
  private Long id;

  @Pattern(regexp = "^\\p{L}+([ '\\-]\\p{L}+)*$", message = "le nom doit contenir que des lettres")
  @NotBlank(message = "le nom est obligatoire")
  @Size(min = 2, max = 50, message = "la longueur du nom doit être entre 2 et 50 caractères")
  private String lastname;

  @NotBlank(message = "le prénom est obligatoire")
  @Pattern(regexp = "^\\p{L}+([ '\\-]\\p{L}+)*$", message = "le prénom doit contenir que des lettres")
  @Size(min = 2, max = 50, message = "la longueur du prénom doit être entre 2 et 50 caractères")
  private String name;

  @NotBlank(message = "le mail est obligatoire")
  @Email(message = "mail invalide")
  private String mail;

  @URL(message = "site web invalide")
  @Size(max = 255, message = "site web trop long")
  private String website;

  @Past(message = "la date de naissance doit être dans le passé")
  @DateTimeFormat(pattern = "yyyy-MM-dd")
  private LocalDate birthDate;

}
