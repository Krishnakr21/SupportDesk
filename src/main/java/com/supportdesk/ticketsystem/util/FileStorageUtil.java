package com.supportdesk.ticketsystem.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Slf4j
@Component
public class FileStorageUtil {

    private static final String BASE_DIR = "uploads/tickets/";

    public String saveFile(Long ticketId, MultipartFile file) {
        try {
            String folderPath = BASE_DIR + ticketId;
            Files.createDirectories(Paths.get(folderPath));

            String original = file.getOriginalFilename();
            String extension = original != null ? original.substring(original.lastIndexOf(".")) : "";
            String storedName = UUID.randomUUID() + extension;

            Path filePath = Paths.get(folderPath, storedName);

            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            return "/uploads/tickets/" + ticketId + "/" + storedName;

        } catch (IOException e) {
            log.error("File upload failed: {}", e.getMessage());
            throw new RuntimeException("File storage failed");
        }
    }

    public void deleteFile(String fileUrl) {
        try {
            Path path = Paths.get(fileUrl.replaceFirst("/", "")); // remove leading slash
            Files.deleteIfExists(path);
        } catch (Exception e) {
            log.warn("Could not delete file: {}", fileUrl);
        }
    }
}
