package pl.vistula.marketplace.external;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

/**
 * A product that comes from the PARTNER's API (not from our database).
 * Same fields as the shared JSON contract. Extra fields the partner sends are ignored.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ExternalProduct(
        String id,
        String name,
        String description,
        BigDecimal price,
        String currency,
        String category,
        Integer stock,
        String updatedAt
) {
}
