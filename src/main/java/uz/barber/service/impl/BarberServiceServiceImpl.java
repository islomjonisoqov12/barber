package uz.barber.service.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.barber.domain.BarberProfile;
import uz.barber.domain.BarberService;
import uz.barber.domain.User;
import uz.barber.repository.BarberServiceRepository;
import uz.barber.service.BarberProfileService;
import uz.barber.service.BarberServiceService;
import uz.barber.service.dto.BarberServiceDto;
import uz.barber.service.dto.BarberServiceSaveDto;
import uz.barber.service.mapper.BarberServiceMapper;
import uz.barber.web.error.NotFoundException;

@Service
@Transactional
@RequiredArgsConstructor
public class BarberServiceServiceImpl implements BarberServiceService {

    private final BarberServiceRepository barberServiceRepository;
    private final BarberServiceMapper barberServiceMapper;
    private final BarberProfileService barberProfileService;

    @Override
    @Transactional(readOnly = true)
    public List<BarberServiceDto> getMine(User user) {
        BarberProfile profile = barberProfileService.requireOwnProfile(user);
        return barberServiceMapper.toDto(barberServiceRepository.findAllByBarberIdOrderByIdAsc(profile.getId()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<BarberServiceDto> getActiveByBarber(Long barberId) {
        return barberServiceMapper.toDto(barberServiceRepository.findAllByBarberIdAndActiveTrueOrderByIdAsc(barberId));
    }

    @Override
    public BarberServiceDto create(User user, BarberServiceSaveDto dto) {
        BarberService service = BarberService.builder()
                .barber(barberProfileService.requireOwnProfile(user))
                .build();
        barberServiceMapper.partialUpdate(service, dto);
        return barberServiceMapper.toDto(barberServiceRepository.save(service));
    }

    @Override
    public BarberServiceDto update(User user, Long id, BarberServiceSaveDto dto) {
        BarberService service = findOwn(user, id);
        barberServiceMapper.partialUpdate(service, dto);
        return barberServiceMapper.toDto(service);
    }

    @Override
    public BarberServiceDto setActive(User user, Long id, boolean active) {
        BarberService service = findOwn(user, id);
        service.setActive(active);
        return barberServiceMapper.toDto(service);
    }

    @Override
    public void delete(User user, Long id) {
        barberServiceRepository.delete(findOwn(user, id));
    }

    private BarberService findOwn(User user, Long id) {
        BarberProfile profile = barberProfileService.requireOwnProfile(user);
        return barberServiceRepository.findByIdAndBarberId(id, profile.getId())
                .orElseThrow(() -> new NotFoundException("Xizmat topilmadi"));
    }
}
