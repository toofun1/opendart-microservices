package com.opendart.shopping_cart_service.entity;

import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;

@Entity
//@Table(name="Product",schema="public") // İsteğe bağlı olarak tablo adı ve şema ismi özelleştirilebilir.
public class Product {

    @Id
    private long id;
    //  Primary key: Her ürünün benzersiz bir kimliği olacak.
    // Default olarak @GeneratedValue eklenmediği için ID’yi manuel vermen gerekir.
    // Eğer otomatik artan yapmak istiyorsan:
    // @GeneratedValue(strategy = GenerationType.IDENTITY)

    private String title;
    //  Ürün adı

    private String img;
    //  Ürün görseli (URL veya path)

    private String labels;
    //  Ürün etiketleri (örneğin: "indirimli, popüler, yeni")

    private long price;


    private String description;


    private String category;
    // ?? Ürün kategorisi (ör: "Elektronik", "Moda" vb.)

    /**
     *  Many-to-Many İlişki:
     * - Bir ürün birden fazla sepette olabilir.
     * - Bir sepetin içinde birden fazla ürün olabilir.
     *
     * Buradaki "mappedBy = 'products'" demek:
     *  - Bu ilişkiyi "ShoppingCart" entity’sinde "products" alanı yönetiyor.
     *  - Yani burada ayrı bir join tablosu tanımlamıyoruz, yönetim karşı tarafta.
     *
     * Arka planda JPA otomatik olarak bir join tablosu (örn: shopping_cart_products) oluşturur.
     */
    @ManyToMany(mappedBy = "products")
    private Set<ShoppingCart> shoppingCarts;

    // -------------------- GETTER & SETTER --------------------

    public long getId() {
        return id;
    }
    public void setId(long id) {
        this.id = id;
    }

    public long getPrice() {
        return price;
    }
    public void setPrice(long price) {
        this.price = price;
    }

    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }
    public void setCategory(String category) {
        this.category = category;
    }

    public String getTitle() {
        return title;
    }
    public void setTitle(String title) {
        this.title = title;
    }

    public String getImg() {
        return img;
    }
    public void setImg(String img) {
        this.img = img;
    }

    public String getLabels() {
        return labels;
    }
    public void setLabels(String labels) {
        this.labels = labels;
    }

    @JsonIgnore
    public Set<ShoppingCart> getShoppingCarts() {
        return shoppingCarts;
    }
    public void setShoppingCarts(Set<ShoppingCart> shoppingCarts) {
        this.shoppingCarts = shoppingCarts;
    }
}
