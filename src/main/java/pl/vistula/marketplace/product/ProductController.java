package pl.vistula.marketplace.product;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;
import java.util.Map;

/**
 * REST API for OUR products (CRUD). This is the API the partner application calls.
 *
 *   GET    /api/products          -> list all (optional ?name= filter)
 *   GET    /api/products/{id}     -> one product
 *   POST   /api/products          -> create
 *   PUT    /api/products/{id}     -> update
 *   DELETE /api/products/{id}     -> delete
 */
@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")
public class ProductController {

    private final ProductRepository repository;

    public ProductController(ProductRepository repository) {
        this.repository = repository;
    }

    /** Response format agreed with the partner: { "products": [ ... ] } */
    @GetMapping
    public Map<String, List<ProductResponse>> getAll(@RequestParam(required = false) String name) {
        List<Product> rows = (name != null && !name.isBlank())
                ? repository.findByNameContainingIgnoreCase(name.trim())
                : repository.findAll();
        List<ProductResponse> products = rows.stream().map(ProductResponse::from).toList();
        return Map.of("products", products);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getOne(@PathVariable Long id) {
        return repository.findById(id)
                .map(p -> ResponseEntity.ok(ProductResponse.from(p)))   // 200 + product
                .orElse(ResponseEntity.notFound().build());             // 404
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Product product) {
        String error = validate(product);
        if (error != null) {
            return ResponseEntity.badRequest().body(Map.of("error", error));   // 400
        }
        product.setId(null);                 // the database chooses the id
        Product saved = repository.save(product);
        return ResponseEntity.created(URI.create("/api/products/" + saved.getId()))
                .body(ProductResponse.from(saved));                            // 201
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Product changes) {
        String error = validate(changes);
        if (error != null) {
            return ResponseEntity.badRequest().body(Map.of("error", error));   // 400
        }
        return repository.findById(id)
                .<ResponseEntity<?>>map(existing -> {
                    existing.setName(changes.getName());
                    existing.setDescription(changes.getDescription());
                    existing.setPrice(changes.getPrice());
                    existing.setCategory(changes.getCategory());
                    existing.setStock(changes.getStock());
                    return ResponseEntity.ok(ProductResponse.from(repository.save(existing))); // 200
                })
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Product " + id + " not found"))); // 404
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();                          // 404
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();                             // 204
    }

    /** Returns an error message, or null when the product is valid. */
    private String validate(Product p) {
        if (p == null) return "Request body is missing";
        if (p.getName() == null || p.getName().isBlank()) return "name is required";
        if (p.getName().length() > 100) return "name must be at most 100 characters";
        if (p.getPrice() == null || p.getPrice().compareTo(BigDecimal.ZERO) < 0) return "price must be 0 or more";
        if (p.getPrice().compareTo(new BigDecimal("1000000")) > 0) return "price must be at most 1,000,000";
        if (p.getPrice().stripTrailingZeros().scale() > 2) return "price can have at most 2 decimal places";
        if (p.getStock() == null || p.getStock() < 0) return "stock must be 0 or more";
        if (p.getStock() > 1_000_000) return "stock must be at most 1,000,000";
        if (p.getCategory() != null && p.getCategory().length() > 50) return "category must be at most 50 characters";
        return null;
    }
}
