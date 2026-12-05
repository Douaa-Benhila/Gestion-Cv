package myboot.app1.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.validator.constraints.URL;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Activity {
  @Id
  @GeneratedValue(strategy = GenerationType.AUTO)
  private Long id ;

  @NotNull(message = "l'année est obligatoire")
  @Min(value = 1900, message = "année invalide")
  @Max(value = 2040, message = "année invalide")
  @Column(name = "activity_year")
  private Integer  year;

  @NotNull(message = "la nature est obligatoire")
  @Enumerated(EnumType.STRING)
  private Nature nature;

  @NotBlank(message = "le titre est obligatoire")
  private String title;

  @Size(max = 2000, message = "description trop longue")
  private String description;

  @URL(message = "adresse web invalide")
  private String webAdd;

  @ToString.Exclude
  @EqualsAndHashCode.Exclude
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  private Person person;
}
