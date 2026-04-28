package lat.luisdias.stock_app_main_service.stock.services.storage;

import lat.luisdias.stock_app_main_service.stock.infra.util.I18n;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Component
@Primary
public class LocalStorageService implements StorageServiceInterface {

    private final Path rootDir;
    private final String publicBasePath;
    private final Logger logger;

    public LocalStorageService(
            @Value("${app.storage.root-dir}") String rootDir,
            @Value("${app.storage.public-base-path:/files}") String publicBasePath
    ) {
        this.rootDir = Paths.get(rootDir).toAbsolutePath().normalize();
        this.publicBasePath = publicBasePath;
        this.logger = LoggerFactory.getLogger(LocalStorageService.class);
    }

    @Override
    public Map<String, String> uploadFileToFolder(MultipartFile file, String folderName) {
        try {
            validateFile(file);

            String originalFilename = Objects.requireNonNull(file.getOriginalFilename());
            String fileExt = extractExtension(originalFilename);
            String storageId = UUID.randomUUID().toString();

            String normalizedFolder = normalizeFolder(folderName);
            String relativePath = normalizedFolder + "/" + storageId + fileExt;

            Path targetDirectory = rootDir.resolve(normalizedFolder).normalize();
            Path targetFile = rootDir.resolve(relativePath).normalize();

            ensurePathIsInsideRoot(targetDirectory);
            ensurePathIsInsideRoot(targetFile);

            Files.createDirectories(targetDirectory);

            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, targetFile, StandardCopyOption.REPLACE_EXISTING);
            }

            Map<String, String> map = new HashMap<>();
            map.put("url", buildPublicUrl());
            map.put("storageKey", relativePath.replace("\\", "/"));
            return map;

        } catch (RuntimeException | IOException e) {
            logger.error("Local storage error: {}", e.getMessage(), e);
            throw new RuntimeException(I18n.get("exception.runtime"));
        }
    }

    @Override
    public void deleteFileFromFolder(String key) {
        try {
            if (!StringUtils.hasText(key)) {
                return;
            }

            String normalizedKey = key.replace("\\", "/");
            Path filePath = rootDir.resolve(normalizedKey).normalize();
            ensurePathIsInsideRoot(filePath);

            Files.deleteIfExists(filePath);

        } catch (IOException | RuntimeException e) {
            logger.error("Local file deletion error: {}", e.getMessage(), e);
            throw new RuntimeException(I18n.get("exception.runtime"));
        }
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Invalid or empty file.");
        }
    }

    private String extractExtension(String originalFilename) {
        int lastDot = originalFilename.lastIndexOf(".");
        return lastDot >= 0 ? originalFilename.substring(lastDot) : "";
    }

    private String normalizeFolder(String folderName) {
        String folder = folderName == null ? "" : folderName.trim().replace("\\", "/");
        folder = folder.replaceAll("^/+", "").replaceAll("/+$", "");

        if (folder.isBlank()) {
            throw new IllegalArgumentException("Target folder name cannot be blank.");
        }

        return folder;
    }

    private void ensurePathIsInsideRoot(Path path) {
        if (!path.startsWith(rootDir)) {
            throw new IllegalArgumentException("Path is not inside root directory.");
        }
    }

    private String buildPublicUrl() {
        String base = publicBasePath.endsWith("/") ? publicBasePath.substring(0, publicBasePath.length() - 1) : publicBasePath;
        return base + "/";
    }
}