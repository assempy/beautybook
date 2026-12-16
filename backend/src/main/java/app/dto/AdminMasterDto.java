package app.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class AdminMasterDto {

    private Long id;
    private String slug;
    private String fullName;
    private String phone;
    private String category;
    private String district;
    private boolean hidden;
    private long bookingsCount;
    private Double rating;
}
