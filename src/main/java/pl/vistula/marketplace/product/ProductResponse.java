package pl.vistula.marketplace.product;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * One product as JSON, in the format agreed with the partner (shared API contract):
 * { "id": "1", "name": "...", "description": "...", "price": 59.99, "currency": "PLN",
 *   "stock": 25, "category": "...", "updatedAt": "2026-12-06T12:00:00Z" }
 */
public record ProductResponse(
        String id,
        String name,
        String description,
        BigDecimal price,
        String currency,
        Integer stock,
        String category,
        String updatedAt
) {
    /** All our prices are in Polish zloty. */
    public static final String CURRENCY = "PLN";

    /** Converts a database row (Product) into the contract format. */
    public static ProductResponse from(Product p) {
        return new ProductResponse(
                String.valueOf(p.getId()),                                   // id must be a string
                p.getName(),
                p.getDescription() == null ? "" : p.getDescription(),      // never null
                p.getPrice(),
                CURRENCY,
                p.getStock(),
                isBlank(p.getCategory()) ? "General" : p.getCategory(),    // never empty
                (p.getUpdatedAt() == null ? Instant.now() : p.getUpdatedAt()).toString()
        );
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
