package com.cybergyan;

import com.cybergyan.service.PosterStorageService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.Resource;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PosterStorageServiceTest {

    private static final byte[] JPEG_BYTES = new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0, 16, 'J', 'F', 'I', 'F', 0, 1};
    private static final byte[] PNG_BYTES = new byte[]{(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 13};
    private static final byte[] WEBP_BYTES = new byte[]{'R', 'I', 'F', 'F', 20, 0, 0, 0, 'W', 'E', 'B', 'P'};

    @TempDir
    Path tempDir;

    @Test
    void storesValidJpgPngAndWebpWithUniqueUuidFilenames() {
        PosterStorageService storage = new PosterStorageService(tempDir.toString());

        MockMultipartFile jpg = new MockMultipartFile("poster", "../../evil name.jpg", "image/jpeg", JPEG_BYTES);
        MockMultipartFile jpeg = new MockMultipartFile("poster", "photo.jpeg", "image/pjpeg", JPEG_BYTES);
        MockMultipartFile png = new MockMultipartFile("poster", "banner.png", "image/x-png", PNG_BYTES);
        MockMultipartFile webp = new MockMultipartFile("poster", "poster.webp", "", WEBP_BYTES);

        String jpgPath = storage.storePoster(jpg);
        String jpegPath = storage.storePoster(jpeg);
        String pngPath = storage.storePoster(png);
        String webpPath = storage.storePoster(webp);

        assertTrue(jpgPath.matches("^/uploads/events/[a-f0-9-]{36}\\.jpg$"));
        assertTrue(jpegPath.matches("^/uploads/events/[a-f0-9-]{36}\\.jpg$"));
        assertTrue(pngPath.matches("^/uploads/events/[a-f0-9-]{36}\\.png$"));
        assertTrue(webpPath.matches("^/uploads/events/[a-f0-9-]{36}\\.webp$"));
        assertFalse(jpgPath.contains("evil"));

        // Both .jpg and .jpeg map to image/jpeg
        assertEquals("image/jpeg", storage.getContentTypeForFilename("11111111-1111-1111-1111-111111111111.jpg"));
        assertEquals("image/jpeg", storage.getContentTypeForFilename("11111111-1111-1111-1111-111111111111.jpeg"));
        assertTrue(storage.isValidStoredFilename("11111111-1111-1111-1111-111111111111.jpeg"));

        String pngFilename = pngPath.substring(PosterStorageService.PUBLIC_URL_PREFIX.length());
        Resource loaded = storage.loadPoster(pngFilename);
        assertNotNull(loaded);
        assertTrue(loaded.exists());
        assertEquals("image/png", storage.getContentTypeForFilename(pngFilename));

        // Delete removes managed file
        Path physical = tempDir.resolve(pngFilename);
        assertTrue(Files.exists(physical));
        storage.deleteIfManaged(pngPath);
        assertFalse(Files.exists(physical));

        // Safely ignores external URLs and bundled images
        storage.deleteIfManaged("https://example.com/poster.png");
        storage.deleteIfManaged("images/events/conference-agenda.jpg");
    }

    @Test
    void rejectsSpoofedNonImageContentEvenWithImageExtension() {
        PosterStorageService storage = new PosterStorageService(tempDir.toString());
        MockMultipartFile fakeJpg = new MockMultipartFile(
            "poster",
            "fake.jpg",
            "image/jpeg",
            "<script>alert(1)</script>".getBytes()
        );

        assertThrows(IllegalArgumentException.class, () -> storage.storePoster(fakeJpg));
    }

    @Test
    void rejectsOversizedAndEmptyFiles() {
        PosterStorageService storage = new PosterStorageService(tempDir.toString());

        MockMultipartFile empty = new MockMultipartFile("poster", "empty.png", "image/png", new byte[0]);
        assertThrows(IllegalArgumentException.class, () -> storage.storePoster(empty));

        byte[] tooBig = new byte[(int) PosterStorageService.MAX_FILE_SIZE_BYTES + 1];
        System.arraycopy(PNG_BYTES, 0, tooBig, 0, PNG_BYTES.length);
        MockMultipartFile oversized = new MockMultipartFile("poster", "big.png", "image/png", tooBig);
        assertThrows(IllegalArgumentException.class, () -> storage.storePoster(oversized));
    }

    @Test
    void blocksPathTraversalOnLoad() {
        PosterStorageService storage = new PosterStorageService(tempDir.toString());
        assertNull(storage.loadPoster("../application.properties"));
        assertNull(storage.loadPoster("not-a-uuid.png"));
    }
}
