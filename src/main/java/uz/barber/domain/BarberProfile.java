package uz.barber.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import uz.barber.domain.enumeration.BarberType;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
@Table(name = "barber_profiles", indexes = @Index(name = "idx_barber_profiles_lat_lng", columnList = "lat, lng"))
@SQLDelete(sql = "UPDATE barber_profiles SET deleted = true WHERE id = ?")
@SQLRestriction("deleted = false")
public class BarberProfile extends AbstractAuditingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "barber_profiles_seq")
    @SequenceGenerator(name = "barber_profiles_seq", sequenceName = "barber_profiles_seq", allocationSize = 1)
    @Column(name = "id")
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 16)
    private BarberType type;

    @Column(name = "display_name", nullable = false, length = 64)
    private String displayName;

    @Column(name = "bio", length = 500)
    private String bio;

    @Column(name = "experience_years")
    private Short experienceYears;

    @Column(name = "photo_url")
    private String photoUrl;

    @Column(name = "address")
    private String address;

    @Column(name = "lat")
    private Double lat;

    @Column(name = "lng")
    private Double lng;

    @Builder.Default
    @ColumnDefault("30")
    @Column(name = "avg_service_minutes", nullable = false)
    private Integer avgServiceMinutes = 30;

    @Builder.Default
    @ColumnDefault("false")
    @Column(name = "is_working_now", nullable = false)
    private Boolean workingNow = false;

    @Builder.Default
    @ColumnDefault("false")
    @Column(name = "home_service_enabled", nullable = false)
    private Boolean homeServiceEnabled = false;

    @Column(name = "home_service_extra_price")
    private Long homeServiceExtraPrice;

    @Column(name = "home_service_radius_km")
    private Integer homeServiceRadiusKm;

    @Builder.Default
    @ColumnDefault("50")
    @Column(name = "deposit_percent", nullable = false)
    private Short depositPercent = 50;

    @Builder.Default
    @ColumnDefault("false")
    @Column(name = "group_booking_enabled", nullable = false)
    private Boolean groupBookingEnabled = false;

    @Builder.Default
    @ColumnDefault("false")
    @Column(name = "camera_enabled", nullable = false)
    private Boolean cameraEnabled = false;

    @Column(name = "holiday_mode_until")
    private LocalDate holidayModeUntil;

    @Column(name = "rating_avg", precision = 2, scale = 1)
    private BigDecimal ratingAvg;

    @Builder.Default
    @ColumnDefault("0")
    @Column(name = "rating_count", nullable = false)
    private Integer ratingCount = 0;

    @Builder.Default
    @ColumnDefault("false")
    @Column(name = "deleted", nullable = false)
    private Boolean deleted = false;

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        return o instanceof BarberProfile other && id != null && id.equals(other.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
