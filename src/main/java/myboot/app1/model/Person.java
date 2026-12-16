package myboot.app1.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.validator.constraints.URL;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(indexes = @Index(columnList = "lastname, name")) // accelere le tri de la liste par  nom et prénom

public class Person {
  @Id
  @GeneratedValue(strategy = GenerationType.AUTO)
  private Long id;

  @Column(nullable = false)
  @Pattern(regexp ="^\\p{L}+([ '\\-]\\p{L}+)*$",message ="le nom doit contenir que des lettres")
  @NotBlank(message="le nom est obligatoire")
  @Size(min=2, max=50 , message=  "la longueur du nom doit être entre 2 et 50 caractères")
  private String lastname;

  @Column(nullable = false)
  @NotBlank(message="le prénom est obligatoire")
  @Pattern(regexp ="^\\p{L}+([ '\\-]\\p{L}+)*$",message ="prénom doit contenir que des lettres")
  @Size(min=2, max=50 , message= "la longueur du prénom doit être entre 2 et 50 caractères")
  private String name;

  @NotBlank(message = "le mail est obligatoire")
  @Email(message = "mail invalide")
  @Column(nullable = false,unique = true)
  private String mail;

  @URL(message = "site web invalide")
  @Size(max = 255, message = "url trop long")
  private String website;

  @Past(message = "la date de naissance doit être dans le passé")
  private LocalDate birthDate;

  @Column(nullable = false)
  @ToString.Exclude
  @NotBlank(message = "le mot de passe est obligatoire")
  private String password ;

  @ToString.Exclude
  @OneToMany(mappedBy = "person", cascade = CascadeType.ALL , orphanRemoval = true)
  @EqualsAndHashCode.Exclude
  private List<Activity> activities = new ArrayList<>();


}
