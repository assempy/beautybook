package app.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class BookingDto {

    private Long id;
    private Long masterId;
    private String masterSlug;
    private String masterName;
    private Long clientId;
    private String clientName;
    private String clientPhone;
    private Long serviceId;
    private String serviceName;
    private Integer durationMin;
    private Integer priceKzt;
    private String startTime;
    private String endTime;
    private String status;
    private String comment;
    private boolean canCancel;
    private boolean canReschedule;
    private boolean canReview;
    private boolean canComplete;
    private Integer rating;
}
