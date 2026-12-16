package app.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class MasterCardDto {

    private Long id;
    private String slug;
    private String fullName;
    private String initials;
    private String category;
    private String categoryLabel;
    private String title;
    private String city;
    private String district;
    private String photoUrl;
    private Integer minPrice;
    private Double rating;
    private long reviewsCount;
}
