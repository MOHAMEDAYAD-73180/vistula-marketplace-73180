package pl.vistula.marketplace.external;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * GET /api/external-products
 * Our web page calls THIS endpoint; our backend then calls the partner's API.
 * Always answers 200 - even when the partner is down (see "available" field).
 */
@RestController
@CrossOrigin(origins = "*")
public class ExternalProductController {

    private final PartnerApiClient partnerApiClient;

    public ExternalProductController(PartnerApiClient partnerApiClient) {
        this.partnerApiClient = partnerApiClient;
    }

    @GetMapping("/api/external-products")
    public ExternalProductsResponse getExternalProducts() {
        return partnerApiClient.fetchProducts();
    }
}
