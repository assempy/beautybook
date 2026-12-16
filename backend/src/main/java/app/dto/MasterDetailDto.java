package app.dto;

import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class MasterDetailDto {

    private Long id;
    private String slug;
    private String fullName;
    private String initials;
    private String category;
    private String title;
    private String city;
    private String district;
    private String address;
    private String bio;
    private String photoUrl;
    private Double rating;
    private long reviewsCount;
    private List<ServiceDto> services;
    private List<ReviewDto> reviews;
}
