package app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class RegisterRequest {

    @NotBlank(message = "Enter your full name")
    @Size(min = 2, max = 60, message = "Name must be 2 to 60 characters")
    private String fullName;

    @NotBlank(message = "Enter your phone number")
    private String phone;

    @NotBlank(message = "Enter a password")
    @Size(min = 6, max = 50, message = "Password must be at least 6 characters")
    private String password;

    @NotBlank(message = "Confirm the password")
    private String confirmPassword;

    // "I also want to work as a master" checkbox
    private boolean wantsMaster;
}
