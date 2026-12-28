package com.cybergyan.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Safely validates, stores, serves, and deletes uploaded event poster images.
 * - Verifies actual image magic bytes (JPG, PNG, WebP) instead of trusting client extensions/headers.
 * - Enforces a strict 5 MB maximum size.
 * - Generates random UUID filenames; never uses original filenames as storage paths.
 * - Stores files outside src/ in a configurable directory (app.upload.events-dir).
 */
@Service
public class PosterStorageService {

    public static final long MAX_FILE_SIZE_BYTES = 5L * 1024 * 1024;
    public static final String PUBLIC_URL_PREFIX = "/uploads/events/";

    private static final Pattern SAFE_FILENAME_PATTERN = Pattern.compile("^[a-f0-9-]{36}\\.(jpg|jpeg|png|webp)$");

    private final Path uploadDir;

    public PosterStorageService(@Value("${app.upload.events-dir:uploads/events}") String eventsDir) {
        this.uploadDir = Paths.get(eventsDir).toAbsolutePath().normalize();
    }

    /**
     * Validates and stores the uploaded poster, returning its relative public path
     * (e.g. "/uploads/events/<uuid>.jpg").
     */
    public String storePoster(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Poster image file is empty.");
        }
        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new IllegalArgumentException("Poster image must not exceed 5 MB.");
        }

        byte[] header = readHeaderBytes(file);
        String extension = detectImageExtension(header);
        if (extension == null) {
            throw new IllegalArgumentException("Invalid image file. Only genuine JPG, JPEG, PNG, and WebP images are allowed.");
        }

        String storedFilename = UUID.randomUUID() + "." + extension;
        Path targetPath = resolveSafePath(storedFilename);

        try {
            Files.createDirectories(uploadDir);
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, targetPath, StandardCopyOption.REPLACE_EXISTING);
            }
            return PUBLIC_URL_PREFIX + storedFilename;
        } catch (IOException ex) {
            deleteQuietly(targetPath);
            throw new IllegalStateException("Failed to store poster image. Please try again.", ex);
        }
    }

    /**
     * Loads a previously stored poster as a read-only Resource if the filename is valid and exists.
     */
    public Resource loadPoster(String filename) {
        if (!isValidStoredFilename(filename)) {
            return null;
        }
        Path filePath = resolveSafePath(filename);
        if (!Files.exists(filePath) || !Files.isRegularFile(filePath) || !Files.isReadable(filePath)) {
            return null;
        }
        try {
            return new UrlResource(filePath.toUri());
        } catch (MalformedURLException ex) {
            return null;
        }
    }

    /**
     * Deletes a managed uploaded poster file. Safely ignores external URLs,
     * static images/ assets, null values, and missing files.
     */
    public void deleteIfManaged(String posterPath) {
        if (posterPath == null || !posterPath.startsWith(PUBLIC_URL_PREFIX)) {
            return;
        }
        String filename = posterPath.substring(PUBLIC_URL_PREFIX.length());
        if (!isValidStoredFilename(filename)) {
            return;
        }
        deleteQuietly(resolveSafePath(filename));
    }

    public boolean isValidStoredFilename(String filename) {
        return filename != null && SAFE_FILENAME_PATTERN.matcher(filename).matches();
    }

    public String getContentTypeForFilename(String filename) {
        String lower = filename.toLowerCase();
        if (lower.endsWith(".png")) {
            return "image/png";
        }
        if (lower.endsWith(".webp")) {
            return "image/webp";
        }
        // Both .jpg and .jpeg map to image/jpeg
        return "image/jpeg";
    }

    private Path resolveSafePath(String filename) {
        Path resolved = uploadDir.resolve(filename).normalize();
        if (!resolved.startsWith(uploadDir)) {
            throw new IllegalArgumentException("Invalid poster storage path.");
        }
        return resolved;
    }

    private byte[] readHeaderBytes(MultipartFile file) {
        byte[] header = new byte[12];
        try (InputStream in = file.getInputStream()) {
            int totalRead = 0;
            while (totalRead < header.length) {
                int read = in.read(header, totalRead, header.length - totalRead);
                if (read == -1) {
                    break;
                }
                totalRead += read;
            }
            if (totalRead < header.length) {
                byte[] shorter = new byte[totalRead];
                System.arraycopy(header, 0, shorter, 0, totalRead);
                return shorter;
            }
            return header;
        } catch (IOException ex) {
            throw new IllegalArgumentException("Could not read uploaded image file.", ex);
        }
    }

    /**
     * Detects image format strictly from file signature (magic bytes).
     */
    private String detectImageExtension(byte[] bytes) {
        if (bytes.length >= 3
            && (bytes[0] & 0xFF) == 0xFF
            && (bytes[1] & 0xFF) == 0xD8
            && (bytes[2] & 0xFF) == 0xFF) {
            return "jpg";
        }

        if (bytes.length >= 8
            && (bytes[0] & 0xFF) == 0x89
            && bytes[1] == 0x50
            && bytes[2] == 0x4E
            && bytes[3] == 0x47
            && (bytes[4] & 0xFF) == 0x0D
            && (bytes[5] & 0xFF) == 0x0A
            && (bytes[6] & 0xFF) == 0x1A
            && (bytes[7] & 0xFF) == 0x0A) {
            return "png";
        }

        if (bytes.length >= 12
            && bytes[0] == 'R' && bytes[1] == 'I' && bytes[2] == 'F' && bytes[3] == 'F'
            && bytes[8] == 'W' && bytes[9] == 'E' && bytes[10] == 'B' && bytes[11] == 'P') {
            return "webp";
        }

        return null;
    }

    private void deleteQuietly(Path path) {
        try {
            Files.deleteIfExists(path);
        } catch (IOException ignored) {
            // Non-fatal cleanup failure
        }
    }
}
