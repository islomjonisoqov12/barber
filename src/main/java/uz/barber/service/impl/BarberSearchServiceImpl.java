package uz.barber.service.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import uz.barber.criteria.NearbyBarberCriteria;
import uz.barber.domain.User;
import uz.barber.domain.enumeration.BarberType;
import uz.barber.domain.enumeration.Gender;
import uz.barber.repository.BarberProfileRepository;
import uz.barber.security.RoleGuard;
import uz.barber.service.BarberSearchService;
import uz.barber.service.LiveService;
import uz.barber.service.dto.NearbyBarberDto;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class BarberSearchServiceImpl implements BarberSearchService {

    private static final TypeReference<List<NearbyBarberDto>> NEARBY_LIST = new TypeReference<>() {
    };

    private final BarberProfileRepository barberProfileRepository;
    private final ObjectMapper objectMapper;
    private final LiveService liveService;

    @Override
    public List<NearbyBarberDto> findNearby(User user, NearbyBarberCriteria criteria) {
        RoleGuard.requireClient(user);
        BarberType type = criteria.getType() != null ? criteria.getType() : typeFor(user.getGender());
        String json = barberProfileRepository.findNearbyJson(
                criteria.getLat(), criteria.getLng(), criteria.getRadiusKm(),
                type == null ? null : type.name(),
                criteria.getHomeService(), criteria.getOpenNow(), criteria.getMinRating());
        List<NearbyBarberDto> barbers = objectMapper.readValue(json, NEARBY_LIST);
        barbers.forEach(barber -> barber.setLive(liveService.isLive(barber.getId())));
        return barbers;
    }

    // Men are shown barbershops, women are shown salons
    private static BarberType typeFor(Gender gender) {
        if (gender == null) {
            return null;
        }
        return gender == Gender.MALE ? BarberType.BARBERSHOP : BarberType.SALON;
    }
}
