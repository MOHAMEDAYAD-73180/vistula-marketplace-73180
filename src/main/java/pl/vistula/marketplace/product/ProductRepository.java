package pl.vistula.marketplace.product;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Spring Data writes the SQL for us: findAll, findById, save, deleteById...
 */
public interface ProductRepository extends JpaRepository<Product, Long> {

    /** Used by GET /api/products?name=... (search). */
    List<Product> findByNameContainingIgnoreCase(String name);
}
