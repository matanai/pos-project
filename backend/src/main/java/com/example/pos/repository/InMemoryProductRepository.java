package com.example.pos.repository;

import com.example.pos.model.Product;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.*;

/**
 * Immutable, in-memory repository of static products, built once at startup
 */
@Repository("inMemory")
@Profile( {"test", "inmem"} )
public final class InMemoryProductRepository implements ProductRepository {

    private static final String IMG_HOST = "https://static.vecteezy.com/system/resources/previews";

    private static final List<Product> ALL_PRODUCTS = List.of(
            new Product("P0001","Coffee","20250001", BigDecimal.valueOf(12.99), IMG_HOST + "/041/290/274/non_2x/ai-generated-coffee-beans-in-the-sack-isolated-on-transparent-background-png.png"),
            new Product("P0002","Milk","20250002", BigDecimal.valueOf(1.29), IMG_HOST + "/048/094/360/non_2x/a-milk-glass-with-splash-on-transparent-backdrop-free-png.png"),
            new Product("P0003","Bread","20250003", BigDecimal.valueOf(1.79), IMG_HOST + "/044/013/366/non_2x/bread-slice-on-white-transparent-background-format-png.png"),
            new Product("P0004","Cottage Cheese","20250004", BigDecimal.valueOf(2.29), IMG_HOST + "/045/838/895/non_2x/cottage-cheese-in-a-bowl-on-transparent-background-png.png"),
            new Product("P0005","Still Water","20250005", BigDecimal.valueOf(0.90), IMG_HOST + "/047/420/976/non_2x/trendy-water-caps-and-bottles-elevate-your-hydration-game-free-png.png"),
            new Product("P0006","Sparkling Water","20250006", BigDecimal.valueOf(0.95), IMG_HOST + "/049/648/642/non_2x/sparkling-water-in-a-glass-bottle-with-transparent-background-refreshing-beverage-with-fizzy-bubbles-png.png"),
            new Product("P0007","Yogurt","20250007", BigDecimal.valueOf(1.50), IMG_HOST + "/027/291/697/non_2x/healthy-breakfast-with-fresh-greek-yogurt-free-png.png"),
            new Product("P0008","Cheese","20250008", BigDecimal.valueOf(4.95), IMG_HOST + "/047/601/341/non_2x/sliced-cheddar-cheese-pieces-cut-out-stock-png.png"),
            new Product("P0009","Cucumber","20250009", BigDecimal.valueOf(1.20), IMG_HOST + "/029/720/727/non_2x/cucumber-transparent-background-png.png"),
            new Product("P0010","Banana","20250010", BigDecimal.valueOf(2.56), IMG_HOST + "/015/100/112/non_2x/bunch-of-bananas-free-png.png"),
            new Product("P0011","Strawberry","20250011", BigDecimal.valueOf(6.45), IMG_HOST + "/029/200/252/non_2x/strawberry-transparent-background-free-png.png"),
            new Product("P0012","Apples","20250012", BigDecimal.valueOf(3.20), IMG_HOST + "/008/530/045/non_2x/fresh-green-apples-cutout-file-png.png"),
            new Product("P0013","Beef","20250013", BigDecimal.valueOf(15.90), IMG_HOST + "/035/277/176/non_2x/ai-generated-fresh-raw-beef-steak-isolated-on-a-transparent-background-png.png"),
            new Product("P0014","Onions","20250014", BigDecimal.valueOf(0.56), IMG_HOST + "/019/908/309/non_2x/one-fresh-golden-onion-bulb-with-half-or-slice-isolated-with-clipping-path-in-file-format-concept-of-healthy-vegetable-or-food-png.png"),
            new Product("P0015","Honey","20250015", BigDecimal.valueOf(5.10), IMG_HOST + "/051/965/937/non_2x/fresh-honeycomb-with-honey-on-transparent-background-free-png.png")
    );

    private final Map<String, Product> productsByIdMap = new HashMap<>();
    private final Map<String, Product> productsByBarcodeMap = new HashMap<>();

    public InMemoryProductRepository() {
        ALL_PRODUCTS.forEach(product -> {
           productsByIdMap.put(product.id(), product);
           productsByBarcodeMap.put(product.barcode(), product);
        });
    }

    @Override
    public List<Product> findAll() {
        return ALL_PRODUCTS;
    }

    @Override
    public Optional<Product> findById(String id) {
        return Optional.ofNullable(productsByIdMap.get(Objects.requireNonNull(id, "id")));
    }

    @Override
    public Optional<Product> findByBarcode(String barcode) {
        return Optional.ofNullable(productsByBarcodeMap.get(Objects.requireNonNull(barcode, "barcode")));
    }
}
