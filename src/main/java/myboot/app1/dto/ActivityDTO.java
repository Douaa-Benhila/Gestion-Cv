package myboot.app1.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import myboot.app1.model.Nature;
import org.hibernate.validator.constraints.URL;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ActivityDTO {
  private Long id;

  @NotNull(message = "l'année est obligatoire")
  @Min(value = 1900, message = "année invalide")
  @Max(value = 2040, message = "année invalide")
  private Integer year;

  @NotNull(message = "la nature est obligatoire")
  private Nature nature;

  @NotBlank(message = "le titre est obligatoire")
  @Size(max = 255, message = "titre trop long")
  private String title;

  @Size(max = 2000, message = "description trop longue")
  private String description;

  @URL(message = "adresse web invalide")
  @Size(max = 255, message = "adresse web trop longue")
  private String webAdd;

}
