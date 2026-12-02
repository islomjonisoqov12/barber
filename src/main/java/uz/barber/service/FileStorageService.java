package uz.barber.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {

    String URL_PREFIX = "/uploads/";

    /**
     * Saves the image and returns its public URL path, e.g. "/uploads/3f2a....jpg".
     */
    String storeImage(MultipartFile file);
}
