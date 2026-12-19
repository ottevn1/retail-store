package ru.university.retailstore.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.TreeMap;
import org.springframework.data.domain.Page;
import org.springframework.context.ApplicationEventPublisher;
import ru.university.retailstore.event.LowStockEvent;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import ru.university.retailstore.dto.*;
import ru.university.retailstore.exception.ApiException;
import ru.university.retailstore.model.*;
import ru.university.retailstore.repository.*;
import ru.university.retailstore.spec.SaleSpecifications;
import ru.university.retailstore.security.CurrentUser;

@Service
@RequiredArgsConstructor
public class SaleService {
    private final SaleRepository repository;
    private final StoreRepository storeRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final ProductStockRepository stockRepository;
    private final ApplicationEventPublisher events;

    @Transactional
    public SaleResponse create(SaleRequest request) {
        CurrentUser actor = CurrentUser.get();
        if (actor != null && actor.role() == Role.CASHIER && !actor.id().equals(request.cashierId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Кассир может регистрировать продажи только от своего имени");
        }
        Store store = storeRepository.findById(request.storeId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Нет магазина"));
        User cashier = userRepository.findById(request.cashierId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Нет кассира"));
        TreeMap<Long, Long> quantities = new TreeMap<>();
        for (SaleItemRequest item : request.items()) {
            quantities.merge(item.productId(), item.quantity().longValue(), Long::sum);
        }
        Sale sale = Sale.builder().store(store).cashier(cashier).soldAt(LocalDateTime.now()).build();
        for (var entry : quantities.entrySet()) {
            Product product = productRepository.findLockedById(entry.getKey())
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Нет товара"));
            ProductStock stock = stockRepository.findByProductIdAndStoreId(product.getId(), store.getId())
                    .orElseThrow(() -> new ApiException(HttpStatus.CONFLICT, "Нет товара в магазине"));
            if (entry.getValue() > stock.getQuantity()) {
                throw new ApiException(HttpStatus.CONFLICT, "Мало товара: " + product.getTitle());
            }
            int quantity = entry.getValue().intValue();
            int previous = stock.getQuantity();
            stock.setQuantity(previous - quantity);
            if (previous >= 5 && stock.getQuantity() < 5) {
                events.publishEvent(new LowStockEvent(product.getId(), product.getTitle(), store.getId(), stock.getQuantity()));
            }
            product.setStockQuantity(product.getStockQuantity() - quantity);
            sale.addItem(SaleItem.builder().product(product).quantity(quantity)
                    .priceAtSaleTime(product.getPrice()).build());
        }
        return toResponse(repository.save(sale));
    }

    @Transactional(readOnly = true)
    public Page<SaleResponse> search(Long storeId, LocalDate from, LocalDate to, Pageable pageable) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Неверный период");
        }
        return repository.findAll(SaleSpecifications.withFilter(storeId, from, to), pageable).map(this::toResponse);
    }

    private SaleResponse toResponse(Sale sale) {
        var items = sale.getItems().stream().map(item -> new SaleItemResponse(item.getId(), item.getProduct(),
                item.getQuantity(), item.getPriceAtSaleTime())).toList();
        return new SaleResponse(sale.getId(), sale.getStore(), items, sale.getSoldAt(), sale.getCashier());
    }
}
