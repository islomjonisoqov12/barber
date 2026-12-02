package uz.barber.service;

import java.util.List;
import uz.barber.criteria.NearbyBarberCriteria;
import uz.barber.domain.User;
import uz.barber.service.dto.NearbyBarberDto;

public interface BarberSearchService {

    List<NearbyBarberDto> findNearby(User user, NearbyBarberCriteria criteria);
}
