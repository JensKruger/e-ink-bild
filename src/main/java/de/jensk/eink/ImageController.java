package de.jensk.eink;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import javax.imageio.ImageIO;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ImageController {

    private final ImageRenderer renderer;

    public ImageController(ImageRenderer renderer) {
        this.renderer = renderer;
    }

    /** Bilddaten für das Display. */
    @GetMapping("/image.bin")
    public ResponseEntity<byte[]> binary() {
        return respond(MonochromeEncoder.encode(renderer.render()), MediaType.APPLICATION_OCTET_STREAM);
    }

    /** Dasselbe Bild als Vorschau für den Browser. */
    @GetMapping("/image.png")
    public ResponseEntity<byte[]> preview() throws IOException {
        ByteArrayOutputStream png = new ByteArrayOutputStream();
        ImageIO.write(renderer.render(), "png", png);
        return respond(png.toByteArray(), MediaType.IMAGE_PNG);
    }

    /** Spring vergleicht den ETag mit If-None-Match und antwortet bei Gleichheit selbst mit 304. */
    private static ResponseEntity<byte[]> respond(byte[] body, MediaType type) {
        return ResponseEntity.ok()
                .eTag(hash(body))
                .cacheControl(CacheControl.noCache())
                .contentType(type)
                .body(body);
    }

    private static String hash(byte[] body) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(body);
            return HexFormat.of().formatHex(digest, 0, 16);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
