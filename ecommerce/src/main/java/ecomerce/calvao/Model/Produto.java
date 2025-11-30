package ecommerce.calvao.Model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import javafx.beans.property.*;
import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Produto {

    private final StringProperty id = new SimpleStringProperty();
    private final StringProperty name = new SimpleStringProperty();
    private final StringProperty description = new SimpleStringProperty();
    private final DoubleProperty price = new SimpleDoubleProperty();
    private final DoubleProperty promotionalPrice = new SimpleDoubleProperty();
    private final BooleanProperty isPromotionActive = new SimpleBooleanProperty();
    private final IntegerProperty discountPercentage = new SimpleIntegerProperty(0);
    private final StringProperty mainImage = new SimpleStringProperty();
    
    // Novos campos
    private final IntegerProperty stockQuantity = new SimpleIntegerProperty();
    private final DoubleProperty rating = new SimpleDoubleProperty();
    private List<String> images = new ArrayList<>();

    public Produto() {}

    // --- Setters ---
    public void setId(String id) { this.id.set(id); }
    public void setName(String name) { this.name.set(name); }
    public void setDescription(String description) { this.description.set(description); }
    public void setPrice(double price) { this.price.set(price); }
    public void setPromotionalPrice(Double promotionalPrice) { 
        this.promotionalPrice.set(promotionalPrice != null ? promotionalPrice : 0.0);
    }
    public void setIsPromotionActive(boolean isPromotionActive) { 
        this.isPromotionActive.set(isPromotionActive); 
    }
    public void setDiscountPercentage(int discountPercentage) { 
        this.discountPercentage.set(discountPercentage); 
    }
    public void setMainImage(String mainImage) { this.mainImage.set(mainImage); }
    public void setStockQuantity(int stockQuantity) { this.stockQuantity.set(stockQuantity); }
    public void setRating(double rating) { this.rating.set(rating); }
    public void setImages(List<String> images) { this.images = images; }

    // --- Getters ---
    public String getId() { return id.get(); } // <--- IMPORTANTE TER ESTE
    public StringProperty idProperty() { return id; }

    public String getName() { return name.get(); }
    public StringProperty nameProperty() { return name; }
    
    public String getDescription() { return description.get(); }
    public StringProperty descriptionProperty() { return description; }

    public double getPrice() { return price.get(); }
    public DoubleProperty priceProperty() { return price; }

    public double getPromotionalPrice() { return promotionalPrice.get(); }
    public DoubleProperty promotionalPriceProperty() { return promotionalPrice; }

    public boolean isIsPromotionActive() { return isPromotionActive.get(); }
    public BooleanProperty isPromotionActiveProperty() { return isPromotionActive; }

    public int getDiscountPercentage() { return discountPercentage.get(); }
    public String getMainImage() { return mainImage.get(); }
    
    public int getStockQuantity() { return stockQuantity.get(); }
    public IntegerProperty stockQuantityProperty() { return stockQuantity; }
    
    public double getRating() { return rating.get(); }
    public DoubleProperty ratingProperty() { return rating; }
    
    public List<String> getImages() { return images; }
}