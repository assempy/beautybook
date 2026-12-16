package app.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ServiceDto {

    private Long id;
    private String name;
    private Integer durationMin;
    private Integer priceKzt;
}
