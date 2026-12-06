package pl.vistula.marketplace;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;
import pl.vistula.marketplace.external.ExternalProduct;
import pl.vistula.marketplace.external.ExternalProductsResponse;
import pl.vistula.marketplace.external.PartnerApiClient;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PartnerApiClientTest {

    private PartnerApiClient client(String baseUrl) {
        return new PartnerApiClient(RestClient.builder(), new ObjectMapper(),
                "Test Partner", baseUrl, "/api/products", 500, 500);
    }

    @Test
    void partnerDown_returnsUnavailableInsteadOfCrashing() {
        // nothing is listening on port 1 -> connection refused
        ExternalProductsResponse response = client("http://localhost:1").fetchProducts();
        assertFalse(response.available());
        assertTrue(response.products().isEmpty());
    }

    @Test
    void noPartnerConfigured_returnsUnavailable() {
        ExternalProductsResponse response = client("").fetchProducts();
        assertFalse(response.available());
    }
}
