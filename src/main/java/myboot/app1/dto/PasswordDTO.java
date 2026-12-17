package myboot.app1.dto;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PasswordDTO {

    @NotBlank(message = "mot de passe actuel est obligatoire")
    private String currentPassword;

    @NotBlank(message = "nouveau mot de passe est obligatoire")
    private String newPassword;
}