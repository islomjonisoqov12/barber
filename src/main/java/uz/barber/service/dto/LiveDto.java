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
public class LiveDto {

    /** Last pixelated camera frame as a data: URL; null when the camera never sent one. */
    private String imageUrl;
    /** People the camera saw; null when the camera device does not count them. */
    private Integer peopleCount;
    /** The larger of the app queue and the camera estimate. */
    private Integer queueCount;
    /** True when queueCount comes from the camera because it saw more people than the app queue has. */
    private Boolean aiCounted;
    private Instant updatedAt;
    /** A frame arrived within the last minute. */
    private Boolean live;
}
