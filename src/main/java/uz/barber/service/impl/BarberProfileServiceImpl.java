package uz.barber.service.impl;

import java.time.LocalDate;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import uz.barber.domain.BarberProfile;
import uz.barber.domain.User;
import uz.barber.repository.BarberProfileRepository;
import uz.barber.repository.FollowRepository;
import uz.barber.repository.QueueEntryRepository;
import uz.barber.security.RoleGuard;
import uz.barber.service.BarberProfileService;
import uz.barber.service.FileStorageService;
import uz.barber.service.dto.BarberProfileDto;
import uz.barber.service.dto.BarberProfileSaveDto;
import uz.barber.service.mapper.BarberProfileMapper;
import uz.barber.web.error.BadRequestException;
import uz.barber.web.error.ConflictException;
import uz.barber.web.error.NotFoundException;

@Service
@Transactional
@RequiredArgsConstructor
public class BarberProfileServiceImpl implements BarberProfileService {

    private static final Set<Short> DEPOSIT_PERCENTS = Set.of((short) 30, (short) 50, (short) 100);
    private static final int HOLIDAY_MODE_MAX_DAYS = 30;

    private final BarberProfileRepository barberProfileRepository;
    private final QueueEntryRepository queueEntryRepository;
    private final FollowRepository followRepository;
    private final BarberProfileMapper barberProfileMapper;
    private final FileStorageService fileStorageService;

    @Override
    public BarberProfileDto create(User user, BarberProfileSaveDto dto) {
        RoleGuard.requireBarber(user);
        if (barberProfileRepository.existsByUserId(user.getId())) {
            throw new ConflictException("Profil allaqachon yaratilgan");
        }
        requireValidDeposit(dto);
        BarberProfile profile = BarberProfile.builder().user(user).build();
        barberProfileMapper.partialUpdate(profile, dto);
        return barberProfileMapper.toDto(barberProfileRepository.save(profile));
    }

    @Override
    @Transactional(readOnly = true)
    public BarberProfileDto getMine(User user) {
        return barberProfileMapper.toDto(requireOwnProfile(user));
    }

    @Override
    public BarberProfileDto updateMine(User user, BarberProfileSaveDto dto) {
        requireValidDeposit(dto);
        BarberProfile profile = requireOwnProfile(user);
        barberProfileMapper.partialUpdate(profile, dto);
        return barberProfileMapper.toDto(profile);
    }

    @Override
    public BarberProfileDto setHolidayMode(User user, LocalDate until) {
        if (until != null && until.isAfter(LocalDate.now().plusDays(HOLIDAY_MODE_MAX_DAYS))) {
            throw new BadRequestException("Bayram rejimi ko'pi bilan " + HOLIDAY_MODE_MAX_DAYS + " kunga yoqiladi");
        }
        BarberProfile profile = requireOwnProfile(user);
        profile.setHolidayModeUntil(until);
        return barberProfileMapper.toDto(profile);
    }

    @Override
    public BarberProfileDto updatePhoto(User user, MultipartFile file) {
        BarberProfile profile = requireOwnProfile(user);
        profile.setPhotoUrl(fileStorageService.storeImage(file));
        return barberProfileMapper.toDto(profile);
    }

    @Override
    @Transactional(readOnly = true)
    public BarberProfileDto getById(User user, Long id) {
        BarberProfile profile = requireById(id);
        BarberProfileDto dto = barberProfileMapper.toDto(profile);
        int queueCount = queueEntryRepository.countActive(id);
        dto.setQueueCount(queueCount);
        dto.setWaitMinutes(queueCount * profile.getAvgServiceMinutes());
        dto.setFollowing(followRepository.existsByClientIdAndBarberId(user.getId(), id));
        dto.setOwn(profile.getUser().getId().equals(user.getId()));
        return dto;
    }

    @Override
    public BarberProfile requireOwnProfile(User user) {
        RoleGuard.requireBarber(user);
        return barberProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new NotFoundException("Avval sartarosh profilini yarating"));
    }

    @Override
    public BarberProfile requireById(Long id) {
        return barberProfileRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Sartarosh topilmadi"));
    }

    private static void requireValidDeposit(BarberProfileSaveDto dto) {
        if (dto.getDepositPercent() != null && !DEPOSIT_PERCENTS.contains(dto.getDepositPercent())) {
            throw new BadRequestException("Depozit 30%, 50% yoki 100% bo'lishi mumkin");
        }
    }
}
