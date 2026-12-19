package ru.university.retailstore.service;

import java.time.LocalDate;
import java.util.*;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import ru.university.retailstore.dto.*;
import ru.university.retailstore.exception.ApiException;
import ru.university.retailstore.model.*;
import ru.university.retailstore.repository.*;
import ru.university.retailstore.spec.ProductSpecifications;

@Service @RequiredArgsConstructor
public class ProductService {
    private final ProductRepository repository;
    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;
    private final StoreRepository storeRepository;
    private final ProductStockRepository stockRepository;
    private final ProductPhotoRepository photos;
    private final SaleItemRepository items;

    @Transactional(readOnly = true) public List<ProductResponse> search(Long category, Long supplier, boolean lowStock) {
        return repository.findAll(ProductSpecifications.withFilter(category, supplier, lowStock), Sort.by("id"))
                .stream().map(this::toResponse).toList();
    }
    @Transactional(readOnly = true) public ProductResponse get(Long id) {
        return toResponse(repository.findById(id).orElseThrow(() -> missing("Товар")));
    }
    @Transactional public ProductResponse create(ProductRequest request) {
        Product product = new Product();
        fill(product, request.title(), request.categoryId(), request.supplierId(), request.price(),
                request.lastRestockedAt() == null ? LocalDate.now() : request.lastRestockedAt());
        long total = checkStocks(request.stocks()); product.setStockQuantity((int) total); repository.save(product);
        setStocks(product, request.stocks());
        return toResponse(product);
    }
    @Transactional public ProductResponse update(ProductUpdateRequest request) {
        Product product = repository.findLockedById(request.id()).orElseThrow(() -> missing("Товар"));
        long total = checkStocks(request.stocks());
        fill(product, request.title(), request.categoryId(), request.supplierId(), request.price(),
                request.lastRestockedAt() == null ? product.getLastRestockedAt() : request.lastRestockedAt());
        setStocks(product, request.stocks()); product.setStockQuantity((int) total);
        return toResponse(product);
    }
    @Transactional public void delete(Long id) {
        Product product = repository.findLockedById(id).orElseThrow(() -> missing("Товар"));
        if (items.existsByProductId(id)) throw new ApiException(HttpStatus.CONFLICT, "Товар указан в истории продаж и не может быть удалён");
        photos.deleteByProductId(id); stockRepository.deleteByProductId(id); repository.delete(product);
    }
    private void fill(Product product, String title, Long categoryId, Long supplierId, int price, LocalDate restocked) {
        product.setCategory(categoryRepository.findById(categoryId).orElseThrow(() -> missing("Категория")));
        product.setSupplier(supplierRepository.findById(supplierId).orElseThrow(() -> missing("Поставщик")));
        product.setTitle(title.strip()); product.setPrice(price); product.setLastRestockedAt(restocked);
    }
    private long checkStocks(List<StockRequest> stocks) {
        Set<Long> stores = new HashSet<>(); long total = 0;
        for (StockRequest stock : stocks) {
            if (!stores.add(stock.storeId())) throw new ApiException(HttpStatus.BAD_REQUEST, "Магазин указан дважды");
            total += stock.quantity();
            if (!storeRepository.existsById(stock.storeId())) throw missing("Магазин");
        }
        if (total > Integer.MAX_VALUE) throw new ApiException(HttpStatus.BAD_REQUEST, "Слишком большой остаток");
        return total;
    }
    private void setStocks(Product product, List<StockRequest> requests) {
        Map<Long, ProductStock> existing = new HashMap<>();
        for (ProductStock stock : stockRepository.findByProductIdOrderByStoreId(product.getId())) existing.put(stock.getStore().getId(), stock);
        for (StockRequest request : requests) {
            ProductStock stock = existing.remove(request.storeId());
            if (stock == null) stock = ProductStock.builder().product(product)
                    .store(storeRepository.findById(request.storeId()).orElseThrow(() -> missing("Магазин"))).build();
            stock.setQuantity(request.quantity()); stockRepository.save(stock);
        }
        stockRepository.deleteAll(existing.values());
    }
    private ProductResponse toResponse(Product product) {
        List<StockResponse> stocks = stockRepository.findByProductIdOrderByStoreId(product.getId()).stream()
                .map(stock -> new StockResponse(stock.getStore(), stock.getQuantity(), stock.getQuantity() < 5)).toList();
        String photo = photos.existsByProductId(product.getId()) ? "/api/products/" + product.getId() + "/photo" : null;
        return new ProductResponse(product.getId(), product.getTitle(), product.getCategory(), product.getSupplier(),
                product.getPrice(), product.getStockQuantity(), product.getLastRestockedAt(), stocks, photo);
    }
    private ApiException missing(String text) { return new ApiException(HttpStatus.NOT_FOUND, text + ": запись не найдена"); }
}
