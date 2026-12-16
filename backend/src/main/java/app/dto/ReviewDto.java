package app.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ReviewDto {

    private Long id;
    private String clientName;
    private String serviceName;
    private Integer rating;
    private String comment;
    private String createdAt;
}
