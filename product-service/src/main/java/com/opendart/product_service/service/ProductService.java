package com.opendart.product_service.service;

import com.opendart.product_service.entity.Product;
import com.opendart.product_service.repository.ProductRepository;
import net.coobird.thumbnailator.Thumbnails;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Service
public class ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductService.class);

    private final ProductRepository productRepository;

    @Value("${product.images.dir}")
    private String imagesDir;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // --- Mevcut metodlar ---
    public ResponseEntity<Product> getProductById(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found in DB"));
        return ResponseEntity.ok(product);
    }

    public ResponseEntity<List<Product>> allProducts() {
        List<Product> productList = productRepository.findAll();
        return ResponseEntity.ok(productList);
    }

    public ResponseEntity<Product> createProduct(Product product) {
        return ResponseEntity.ok().body(productRepository.save(product));
    }

    // --- Yeni: multipart/form-data ile resim upload + create ---
    public ResponseEntity<Product> createProductWithImage(
            String title,
            Double price,
            String category,
            String labels,
            String description,
            MultipartFile imageFile
    ) {
        try {
            // Image klasör yolu (Windows/Unix uyumlu)
            String imagesDir = "./images/products/";
            Path imgDirPath = Paths.get(imagesDir);
            if (!Files.exists(imgDirPath)) {
                Files.createDirectories(imgDirPath);
            }

            // Desteklenen image tipleri
            String contentType = imageFile.getContentType();
            if (contentType == null ||
                    !(contentType.equalsIgnoreCase("image/png") ||
                            contentType.equalsIgnoreCase("image/jpeg") ||
                            contentType.equalsIgnoreCase("image/jpg"))) {
                throw new RuntimeException("Unsupported image type");
            }

            // Dosya adı oluşturma
            String original = imageFile.getOriginalFilename();
            String ext = (original != null && original.contains(".")) ? original.substring(original.lastIndexOf(".") + 1) : "png";
            String filename = System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8) + "." + ext;
            Path target = imgDirPath.resolve(filename);

            // Image resize (510x600)
            try (InputStream in = imageFile.getInputStream()) {
                BufferedImage img = ImageIO.read(in);
                if (img == null) throw new RuntimeException("Invalid image file");
                Thumbnails.of(img)
                        .size(510, 600)
                        .outputFormat(ext)
                        .toFile(target.toFile());
            }

            // Product entity set
            Product p = new Product();
            p.setTitle(title);
            p.setPrice(price != null ? price.longValue() : 0L);
            p.setCategory(category);
            p.setLabels(labels);
            p.setDescription(description);
            p.setImg(filename);

            Product saved = productRepository.save(p);
            return ResponseEntity.ok(saved);

        } catch (Exception e) {
            throw new RuntimeException("Product creation failed: " + e.getMessage(), e);
        }
    }

    public ResponseEntity<Product> updateProduct(Long productId, Product updatedProduct) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found in DB"));

        product.setTitle(updatedProduct.getTitle());
        product.setImg(updatedProduct.getImg());
        product.setPrice(updatedProduct.getPrice());
        product.setCategory(updatedProduct.getCategory());
        product.setDescription(updatedProduct.getDescription());
        product.setLabels(updatedProduct.getLabels());

        productRepository.save(product);
        return ResponseEntity.ok(product);
    }

    public ResponseEntity<String> deleteProduct(Long id) {
        if (productRepository.existsById(id)) {
            productRepository.deleteById(id);
            return ResponseEntity.ok("Product deleted successfully");
        } else {
            throw new RuntimeException("Product not found in DB");
        }
    }

    public ResponseEntity<String> deleteAllProducts() {
        productRepository.deleteAll();
        return ResponseEntity.ok("All products deleted successfully");
    }

    // --- Yeni metod: Category adı değiştiğinde ürünleri bulk güncelleme ---
    @Transactional
    public void handleCategoryNameChange(String oldName, String newName) {
        try {
            if (oldName == null || newName == null || oldName.equalsIgnoreCase(newName)) {
                log.debug("Category update ignored (null or same): {} -> {}", oldName, newName);
                return;
            }

            int updatedCount = productRepository.updateCategoryNameForProducts(oldName, newName);
            log.info("Updated {} products: category '{}' -> '{}'", updatedCount, oldName, newName);
        } catch (Exception ex) {
            log.error("Failed to update product categories for '{}' -> '{}': {}", oldName, newName, ex.getMessage(), ex);
            // Hataları fırlatmak yerine burada loglamak tercih edildi
        }
    }

    public Product uploadImage(Long id, MultipartFile file) throws IOException {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        String filename = System.currentTimeMillis() + "_" + file.getOriginalFilename();
        Path filepath = Paths.get("./images/products/", filename);
        Files.copy(file.getInputStream(), filepath, StandardCopyOption.REPLACE_EXISTING);

        product.setImg(filename);
        return productRepository.save(product);
    }

}