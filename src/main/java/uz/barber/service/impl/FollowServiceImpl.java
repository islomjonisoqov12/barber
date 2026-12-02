package uz.barber.service.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import uz.barber.domain.Follow;
import uz.barber.domain.User;
import uz.barber.repository.FollowRepository;
import uz.barber.security.RoleGuard;
import uz.barber.service.BarberProfileService;
import uz.barber.service.FollowService;
import uz.barber.service.dto.FollowDto;
import uz.barber.web.error.NotFoundException;

@Service
@Transactional
@RequiredArgsConstructor
public class FollowServiceImpl implements FollowService {

    private static final TypeReference<List<FollowDto>> FOLLOW_LIST = new TypeReference<>() {
    };

    private final FollowRepository followRepository;
    private final BarberProfileService barberProfileService;
    private final ObjectMapper objectMapper;

    @Override
    public void follow(User user, Long barberId) {
        RoleGuard.requireClient(user);
        if (followRepository.existsByClientIdAndBarberId(user.getId(), barberId)) {
            return;
        }
        Follow follow = Follow.builder()
                .client(user)
                .barber(barberProfileService.requireById(barberId))
                .build();
        followRepository.save(follow);
    }

    @Override
    public void unfollow(User user, Long barberId) {
        RoleGuard.requireClient(user);
        followRepository.findByClientIdAndBarberId(user.getId(), barberId)
                .ifPresent(followRepository::delete);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FollowDto> getMine(User user, Double lat, Double lng) {
        RoleGuard.requireClient(user);
        return objectMapper.readValue(followRepository.findFollowsJson(user.getId(), lat, lng), FOLLOW_LIST);
    }

    @Override
    public void setNotify(User user, Long barberId, boolean notify) {
        RoleGuard.requireClient(user);
        Follow follow = followRepository.findByClientIdAndBarberId(user.getId(), barberId)
                .orElseThrow(() -> new NotFoundException("Siz bu sartaroshga obuna emassiz"));
        follow.setNotify(notify);
    }
}
