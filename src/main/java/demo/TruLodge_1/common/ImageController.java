package demo.TruLodge_1.common;

import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class ImageController {

    private static final String BASE_DIR = "C:/trulodge/uploads/hotels/";

    @GetMapping("/images/hotel/{hotelId}/{fileName:.+}")
    public ResponseEntity<Resource> serveHotelImage(
            @PathVariable Long hotelId,
            @PathVariable String fileName) {

        try {
            Path filePath = Paths.get(BASE_DIR + hotelId).resolve(fileName);
            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists()) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok(resource);

        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}
