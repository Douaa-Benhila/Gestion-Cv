package myboot.app1.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.validator.constraints.URL;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Person {
  @Id
  @GeneratedValue(strategy = GenerationType.AUTO)
  private Long id;

  @Pattern(regexp ="^\\p{L}+([ '\\-]\\p{L}+)*$",message ="le nom doit contenir que des lettres")
  @NotBlank(message="le nom est obligatoire")
  @Size(min=2, max=20 , message= "la longeur du nom ne  doit pas depassé 20 caractères")
  private String lastname;

  @NotBlank(message="le prénom est obligatoire")
  @Pattern(regexp ="^\\p{L}+([ '\\-]\\p{L}+)*$",message ="prénom doit contenir que des lettres")
  @Size(min=2, max=20 , message= "la longeur du prénom ne doit pas  depassé 20 caractères")
  private String name;

  @NotBlank(message = "le mail est obligatoire")
  @Email(message = "mail invalide")
  @Column(unique = true)
  private String mail;

  @URL(message = "site web invalide")
  private String website;

  @Past(message = "la date de naissance doit être dans le passé")
  @DateTimeFormat(pattern = "yyyy-MM-dd")
  private LocalDate birthDate;

  @ToString.Exclude
  @NotBlank(message = "le mot de passe est obligatoire")
  private String password ;

  @ToString.Exclude
  @OneToMany(mappedBy = "person", cascade = CascadeType.ALL)
  @EqualsAndHashCode.Exclude
  private List<Activity> activities = new ArrayList<>();


}
