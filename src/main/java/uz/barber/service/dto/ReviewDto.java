package uz.barber.service.dto;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewDto {

    private Long id;
    private Long replyId;
    private Short rating;
    private String text;
    private String photoUrl;
    private Instant createdDate;
    private Boolean byBarber;
    private UserShortDto author;
    private Long replyCount;
}
