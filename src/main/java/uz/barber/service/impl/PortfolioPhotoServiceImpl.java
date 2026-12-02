package uz.barber.service.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import uz.barber.domain.BarberProfile;
import uz.barber.domain.PortfolioPhoto;
import uz.barber.domain.User;
import uz.barber.repository.PortfolioPhotoRepository;
import uz.barber.service.BarberProfileService;
import uz.barber.service.FileStorageService;
import uz.barber.service.PortfolioPhotoService;
import uz.barber.service.dto.PortfolioPhotoDto;
import uz.barber.service.mapper.PortfolioPhotoMapper;
import uz.barber.web.error.BadRequestException;
import uz.barber.web.error.NotFoundException;

@Service
@Transactional
@RequiredArgsConstructor
public class PortfolioPhotoServiceImpl implements PortfolioPhotoService {

    private static final int MAX_PHOTOS = 6;

    private final PortfolioPhotoRepository portfolioPhotoRepository;
    private final PortfolioPhotoMapper portfolioPhotoMapper;
    private final BarberProfileService barberProfileService;
    private final FileStorageService fileStorageService;

    @Override
    @Transactional(readOnly = true)
    public List<PortfolioPhotoDto> getMine(User user) {
        BarberProfile profile = barberProfileService.requireOwnProfile(user);
        return getByBarber(profile.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PortfolioPhotoDto> getByBarber(Long barberId) {
        return portfolioPhotoMapper.toDto(portfolioPhotoRepository.findAllByBarberIdOrderByIdAsc(barberId));
    }

    @Override
    public PortfolioPhotoDto upload(User user, MultipartFile file) {
        BarberProfile profile = barberProfileService.requireOwnProfile(user);
        if (portfolioPhotoRepository.countByBarberId(profile.getId()) >= MAX_PHOTOS) {
            throw new BadRequestException("Ko'pi bilan " + MAX_PHOTOS + " ta rasm yuklash mumkin");
        }
        PortfolioPhoto photo = PortfolioPhoto.builder()
                .barber(profile)
                .url(fileStorageService.storeImage(file))
                .build();
        return portfolioPhotoMapper.toDto(portfolioPhotoRepository.save(photo));
    }

    @Override
    public void delete(User user, Long id) {
        BarberProfile profile = barberProfileService.requireOwnProfile(user);
        PortfolioPhoto photo = portfolioPhotoRepository.findByIdAndBarberId(id, profile.getId())
                .orElseThrow(() -> new NotFoundException("Rasm topilmadi"));
        portfolioPhotoRepository.delete(photo);
    }
}
