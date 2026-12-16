package app.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ServiceRequest {

    @NotBlank(message = "Enter the service name")
    @Size(max = 80, message = "Name is too long")
    private String name;

    @NotNull(message = "Enter the duration")
    @Min(value = 15, message = "Duration must be at least 15 minutes")
    @Max(value = 480, message = "Duration must be at most 480 minutes")
    private Integer durationMin;

    @NotNull(message = "Enter the price")
    @Min(value = 500, message = "Price must be at least 500 KZT")
    @Max(value = 1000000, message = "Price is too high")
    private Integer priceKzt;
}
