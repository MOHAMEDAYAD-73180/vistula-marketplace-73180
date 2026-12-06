package pl.vistula.marketplace.external;

import java.time.Instant;
import java.util.List;

/**
 * What OUR backend returns at GET /api/external-products.
 *
 * @param source      name of the partner shop
 * @param available   true = partner API answered just now, false = partner is down
 * @param fromCache   true = partner is down, so we show the last list we received
 * @param fetchedAt   when the shown list was received from the partner (null = never)
 * @param message     human-readable status for the web page
 * @param products    the partner's products (can be empty)
 */
public record ExternalProductsResponse(
        String source,
        boolean available,
        boolean fromCache,
        Instant fetchedAt,
        String message,
        List<ExternalProduct> products
) {
}
