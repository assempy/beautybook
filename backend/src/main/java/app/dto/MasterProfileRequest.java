package app.dto;

import app.entity.Category;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class MasterProfileRequest {

    @NotNull(message = "Choose a category")
    private Category category;

    @NotBlank(message = "Enter a city")
    @Size(max = 60)
    private String city;

    @NotBlank(message = "Choose a district")
    @Size(max = 60)
    private String district;

    @Size(max = 200, message = "Address is too long")
    private String address;

    @Size(max = 1000, message = "Bio must be at most 1000 characters")
    private String bio;
}
