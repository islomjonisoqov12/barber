package uz.barber.service.impl;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import uz.barber.config.AppProperties;
import uz.barber.service.FileStorageService;
import uz.barber.web.error.BadRequestException;

@Service
public class FileStorageServiceImpl implements FileStorageService {

    private static final Map<String, String> IMAGE_EXTENSIONS = Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png",
            "image/webp", ".webp");

    private final Path uploadPath;

    public FileStorageServiceImpl(AppProperties properties) {
        this.uploadPath = properties.uploadPath();
    }

    @Override
    public String storeImage(MultipartFile file) {
        String extension = IMAGE_EXTENSIONS.get(file.getContentType());
        if (file.isEmpty() || extension == null) {
            throw new BadRequestException("Faqat JPG, PNG yoki WEBP rasm yuklash mumkin");
        }
        String fileName = UUID.randomUUID() + extension;
        try {
            Files.createDirectories(uploadPath);
            file.transferTo(uploadPath.resolve(fileName));
        } catch (IOException e) {
            throw new UncheckedIOException("Could not save uploaded file", e);
        }
        return URL_PREFIX + fileName;
    }
}
