package uz.barber.service;

import java.util.List;
import org.springframework.web.multipart.MultipartFile;
import uz.barber.domain.User;
import uz.barber.service.dto.PortfolioPhotoDto;

public interface PortfolioPhotoService {

    List<PortfolioPhotoDto> getMine(User user);

    List<PortfolioPhotoDto> getByBarber(Long barberId);

    PortfolioPhotoDto upload(User user, MultipartFile file);

    void delete(User user, Long id);
}
