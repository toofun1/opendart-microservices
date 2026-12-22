package com.opendart.product_service.controller;
import com.opendart.product_service.entity.Product;
import com.opendart.product_service.service.ProductService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:8081/",
        "http://94.73.134.50:8081/", "http://94.73.134.50:3000"})
//@CrossOrigin(origins = "*")
@RequestMapping("api/product")
@Tag(name = "product", description = "Product Endpoints")
public class ProductController {

    @Autowired
    private ProductService productService;

    @GetMapping("{id}")
    public ResponseEntity<Product> getProductById(@PathVariable("id") Long productId) {
        return productService.getProductById(productId);
    }

    // --- Mevcut JSON body ile create (korunuyor) ---
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Product> createProduct(@RequestBody Product product) {
        return productService.createProduct(product);
    }

    // --- Yeni: multipart endpoint (image upload + create) ---
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Product> createProductWithImage(
            @RequestParam("title") String title,
            @RequestParam(value = "price", required = false) Double price,
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "labels", required = false) String labels,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam("image") MultipartFile image
    ) {
        return productService.createProductWithImage(title, price, category, labels, description, image);
    }

    @PutMapping("{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable("id") Long productId,
                                                 @RequestBody Product updatedProduct) {
        return productService.updateProduct(productId, updatedProduct);
    }

    @DeleteMapping("{id}")
    public ResponseEntity<String> deleteById(@PathVariable("id") Long id) {
        return productService.deleteProduct(id);
    }

    @DeleteMapping("/deleteAll")
    public ResponseEntity<String> deleteAll() {
        return productService.deleteAllProducts();
    }

    @GetMapping
    public ResponseEntity<List<Product>> getAll() {
        return productService.allProducts();
    }

    @CrossOrigin(origins = "http://85.159.71.66:3000") // frontend URL
    @PostMapping("{id}/image")
    public ResponseEntity<?> uploadProductImage(
            @PathVariable Long id,
            @RequestParam("image") MultipartFile file) {

        try {
            Product product = productService.uploadImage(id, file); // service’de implement et
            return ResponseEntity.ok(Map.of("filename", product.getImg()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

}

