package pl.vistula.marketplace.info;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * GET /api/info - who owns this app and which partner it talks to.
 * Also useful as a quick "is the app alive?" check.
 */
@RestController
@CrossOrigin(origins = "*")
public class InfoController {

    @Value("${app.store-name}")
    private String storeName;

    @Value("${app.student-id}")
    private String studentId;

    @Value("${partner.name}")
    private String partnerName;

    @Value("${partner.base-url}")
    private String partnerBaseUrl;

    @GetMapping("/api/info")
    public Map<String, Object> info() {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("application", storeName);
        info.put("studentId", studentId);
        info.put("partner", partnerName);
        info.put("partnerApi", partnerBaseUrl.isBlank() ? "not configured" : partnerBaseUrl);
        info.put("status", "UP");
        return info;
    }
}
