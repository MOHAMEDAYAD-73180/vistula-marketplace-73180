package pl.vistula.marketplace.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import pl.vistula.marketplace.product.Product;
import pl.vistula.marketplace.product.ProductRepository;

import java.math.BigDecimal;

/**
 * Puts a few demo products into the database the first time the app starts
 * (only when the table is empty).
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final ProductRepository repository;

    public DataSeeder(ProductRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }
        repository.save(new Product("Wireless Mouse", "Ergonomic 2.4 GHz mouse, 1600 DPI",
                new BigDecimal("59.99"), "Accessories", 25));
        repository.save(new Product("Mechanical Keyboard", "TKL keyboard with brown switches",
                new BigDecimal("249.00"), "Accessories", 12));
        repository.save(new Product("USB-C Hub 7-in-1", "HDMI 4K, 3x USB-A, SD, microSD, PD 100 W",
                new BigDecimal("129.50"), "Adapters", 30));
        repository.save(new Product("Wi-Fi 6 Router", "Dual-band AX3000 router with WPA3",
                new BigDecimal("399.00"), "Networking", 8));
        repository.save(new Product("Cat6 Ethernet Cable 5 m", "Shielded S/FTP patch cable",
                new BigDecimal("24.90"), "Networking", 100));
    }
}
