package app.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class MasterProfileDto {

    private Long id;
    private String slug;
    private String fullName;
    private String category;
    private String city;
    private String district;
    private String address;
    private String bio;
    private String photoUrl;
    private boolean hidden;
}
