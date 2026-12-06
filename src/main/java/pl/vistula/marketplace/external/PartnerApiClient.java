package pl.vistula.marketplace.external;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Calls the PARTNER's REST API from OUR backend (server-to-server).
 * We never touch the partner's database - only their HTTP API.
 *
 * If the partner is down / slow / returns an error:
 *   - we do NOT crash, we return available=false with a message
 *   - if we received their products before, we show that last copy (fromCache=true)
 */
@Service
public class PartnerApiClient {

    private static final Logger log = LoggerFactory.getLogger(PartnerApiClient.class);

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final String partnerName;
    private final String baseUrl;
    private final String productsPath;

    /** Last successful answer from the partner (simple in-memory cache). */
    private volatile List<ExternalProduct> lastProducts = null;
    private volatile Instant lastFetchedAt = null;

    public PartnerApiClient(RestClient.Builder builder,
                            ObjectMapper objectMapper,
                            @Value("${partner.name}") String partnerName,
                            @Value("${partner.base-url}") String baseUrl,
                            @Value("${partner.products-path}") String productsPath,
                            @Value("${partner.connect-timeout-ms}") long connectTimeoutMs,
                            @Value("${partner.read-timeout-ms}") long readTimeoutMs) {

        // Timeouts: never let a dead partner freeze our page.
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofMillis(connectTimeoutMs));
        factory.setReadTimeout(Duration.ofMillis(readTimeoutMs));

        this.restClient = builder.requestFactory(factory).build();
        this.objectMapper = objectMapper;
        this.partnerName = partnerName;
        this.baseUrl = stripTrailingSlash(baseUrl);
        this.productsPath = productsPath.startsWith("/") ? productsPath : "/" + productsPath;
    }

    public ExternalProductsResponse fetchProducts() {
        if (baseUrl.isBlank()) {
            return new ExternalProductsResponse(partnerName, false, false, null,
                    "Partner API URL is not configured (set PARTNER_API_URL).", List.of());
        }

        String url = baseUrl + productsPath;
        try {
            String json = restClient.get()
                    .uri(url)
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()               // throws an exception on 4xx / 5xx
                    .body(String.class);

            List<ExternalProduct> products = parseProducts(json);
            lastProducts = products;
            lastFetchedAt = Instant.now();
            return new ExternalProductsResponse(partnerName, true, false, lastFetchedAt,
                    "Live data from " + partnerName + ".", products);

        } catch (Exception e) {
            // Connection refused, timeout, 500 error, invalid JSON... -> partner unavailable
            log.warn("Partner API {} unavailable: {}", url, e.getMessage());

            if (lastProducts != null) {
                return new ExternalProductsResponse(partnerName, false, true, lastFetchedAt,
                        partnerName + " is temporarily unavailable. Showing the last data we received.",
                        lastProducts);
            }
            return new ExternalProductsResponse(partnerName, false, false, null,
                    partnerName + " is temporarily unavailable. Please try again later.", List.of());
        }
    }

    /**
     * The contract says the partner returns a JSON array: [ {...}, {...} ].
     * To be safe we also accept { "products": [...] }, { "content": [...] } or { "data": [...] }.
     */
    List<ExternalProduct> parseProducts(String json) throws Exception {
        JsonNode root = objectMapper.readTree(json);
        JsonNode array = root;
        if (root != null && root.isObject()) {
            for (String key : new String[]{"products", "content", "data", "items"}) {
                if (root.has(key) && root.get(key).isArray()) {
                    array = root.get(key);
                    break;
                }
            }
        }
        if (array == null || !array.isArray()) {
            throw new IllegalStateException("Partner response is not a JSON array of products");
        }
        List<ExternalProduct> result = new ArrayList<>();
        for (JsonNode node : array) {
            result.add(objectMapper.treeToValue(node, ExternalProduct.class));
        }
        return result;
    }

    private static String stripTrailingSlash(String url) {
        if (url == null) return "";
        String trimmed = url.trim();
        while (trimmed.endsWith("/")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        return trimmed;
    }
}
