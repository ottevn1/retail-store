package ru.university.retailstore.service;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import ru.university.retailstore.dto.AbcAnalysisDTO;
import ru.university.retailstore.dto.TopProductDTO;
import ru.university.retailstore.exception.ApiException;
import ru.university.retailstore.model.Product;
import ru.university.retailstore.model.SaleItem;
import ru.university.retailstore.repository.ProductRepository;
import ru.university.retailstore.repository.SaleItemRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AnalyticsService {
    private final SaleItemRepository itemRepository;
    private final ProductRepository productRepository;

    public List<TopProductDTO> topProducts(String period) {
        LocalDate today = LocalDate.now();
        LocalDate from;
        switch (period) {
            case "day" -> from = today;
            case "week" -> from = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            case "month" -> from = today.withDayOfMonth(1);
            case "year" -> from = today.withDayOfYear(1);
            default -> throw new ApiException(HttpStatus.BAD_REQUEST, "Неизвестный период");
        }
        var items = itemRepository.findBySaleSoldAtGreaterThanEqualAndSaleSoldAtLessThan(
                from.atStartOfDay(), today.plusDays(1).atStartOfDay());
        Map<Long, BigDecimal> totals = revenue(items);
        List<TopProductDTO> result = new ArrayList<>();
        for (var product : productRepository.findAll()) {
            if (totals.containsKey(product.getId())) {
                result.add(new TopProductDTO(product, totals.get(product.getId())));
            }
        }
        result.sort(Comparator.comparing(TopProductDTO::totalRevenue).reversed()
                .thenComparing(row -> row.product().getId()));
        return result.stream().limit(10).toList();
    }

    public List<AbcAnalysisDTO> abc() {
        Map<Long, BigDecimal> totals = revenue(itemRepository.findAll());
        var products = new ArrayList<>(productRepository.findAll());
        products.sort(Comparator.comparing((Product p) ->
                totals.getOrDefault(p.getId(), BigDecimal.ZERO)).reversed().thenComparing(p -> p.getId()));
        BigDecimal sum = totals.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal accumulated = BigDecimal.ZERO;
        List<AbcAnalysisDTO> result = new ArrayList<>();
        for (var product : products) {
            BigDecimal amount = totals.getOrDefault(product.getId(), BigDecimal.ZERO);
            String group = "C";
            if (amount.signum() > 0) {
                if (accumulated.compareTo(sum.multiply(new BigDecimal("0.80"))) < 0) {
                    group = "A";
                } else if (accumulated.compareTo(sum.multiply(new BigDecimal("0.95"))) < 0) {
                    group = "B";
                }
            }
            result.add(new AbcAnalysisDTO(product, amount, group));
            accumulated = accumulated.add(amount);
        }
        return result;
    }

    private Map<Long, BigDecimal> revenue(List<SaleItem> items) {
        Map<Long, BigDecimal> totals = new HashMap<>();
        for (SaleItem item : items) {
            BigDecimal amount = BigDecimal.valueOf((long) item.getPriceAtSaleTime() * item.getQuantity());
            totals.merge(item.getProduct().getId(), amount, BigDecimal::add);
        }
        return totals;
    }
}
