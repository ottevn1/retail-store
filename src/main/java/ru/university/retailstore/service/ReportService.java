package ru.university.retailstore.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import ru.university.retailstore.exception.ApiException;
import ru.university.retailstore.model.Category;
import ru.university.retailstore.model.Store;
import ru.university.retailstore.repository.CategoryRepository;
import ru.university.retailstore.repository.SaleItemRepository;

@Service
@RequiredArgsConstructor
public class ReportService {
    private final SaleItemRepository itemRepository;
    private final CategoryRepository categoryRepository;

    @Transactional(readOnly = true)
    public byte[] revenue(LocalDate from, LocalDate to, Long storeId) throws IOException {
        if (to == null) {
            to = LocalDate.now();
        }
        if (from == null) {
            from = to.withDayOfMonth(1);
        }
        if (from.isAfter(to) || ChronoUnit.DAYS.between(from, to) > 16000) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Неверный период");
        }
        var rows = new TreeMap<RevenueKey, BigDecimal>(Comparator.comparing(RevenueKey::date)
                .thenComparing(key -> key.store().getId()).thenComparing(key -> key.category().getId()));
        Map<Long, Map<LocalDate, BigDecimal>> heat = new HashMap<>();
        var items = itemRepository.findBySaleSoldAtGreaterThanEqualAndSaleSoldAtLessThan(
                from.atStartOfDay(), to.plusDays(1).atStartOfDay());
        for (var item : items) {
            Store store = item.getSale().getStore();
            if (storeId != null && !store.getId().equals(storeId)) {
                continue;
            }
            Category category = item.getProduct().getCategory();
            LocalDate date = item.getSale().getSoldAt().toLocalDate();
            BigDecimal amount = BigDecimal.valueOf((long) item.getPriceAtSaleTime() * item.getQuantity());
            rows.merge(new RevenueKey(date, store, category), amount, BigDecimal::add);
            heat.computeIfAbsent(category.getId(), id -> new HashMap<>()).merge(date, amount, BigDecimal::add);
        }
        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            workbook.getProperties().getCoreProperties().setCreator("");
            workbook.getProperties().getCoreProperties().setLastModifiedByUser("");
            workbook.getProperties().getCoreProperties().setDescription("");
            workbook.getProperties().getExtendedProperties().getUnderlyingProperties().setApplication("");
            CellStyle money = workbook.createCellStyle();
            money.setDataFormat(workbook.createDataFormat().getFormat("#,##0.00"));
            Sheet sheet = workbook.createSheet("Выручка");
            Row header = sheet.createRow(0);
            String[] titles = {"Дата", "Магазин", "Категория", "Выручка, руб."};
            for (int i = 0; i < titles.length; i++) {
                header.createCell(i).setCellValue(titles[i]);
            }
            int rowNumber = 1;
            BigDecimal total = BigDecimal.ZERO;
            for (var entry : rows.entrySet()) {
                Row row = sheet.createRow(rowNumber++);
                row.createCell(0).setCellValue(entry.getKey().date().toString());
                row.createCell(1).setCellValue(entry.getKey().store().getAddress());
                row.createCell(2).setCellValue(entry.getKey().category().getName());
                Cell cell = row.createCell(3);
                cell.setCellValue(entry.getValue().doubleValue());
                cell.setCellStyle(money);
                total = total.add(entry.getValue());
            }
            Row totalRow = sheet.createRow(rowNumber);
            totalRow.createCell(0).setCellValue("Итого");
            Cell totalCell = totalRow.createCell(3);
            totalCell.setCellValue(total.doubleValue());
            totalCell.setCellStyle(money);
            sheet.createFreezePane(0, 1);
            sheet.setColumnWidth(0, 14 * 256);
            sheet.setColumnWidth(1, 38 * 256);
            sheet.setColumnWidth(2, 24 * 256);
            sheet.setColumnWidth(3, 22 * 256);

            Sheet heatmap = workbook.createSheet("Тепловая карта");
            Row dates = heatmap.createRow(0);
            dates.createCell(0).setCellValue("Категория");
            int days = (int) ChronoUnit.DAYS.between(from, to) + 1;
            for (int i = 0; i < days; i++) {
                dates.createCell(i + 1).setCellValue(from.plusDays(i).toString());
                heatmap.setColumnWidth(i + 1, 14 * 256);
            }
            int categoryRow = 1;
            for (Category category : categoryRepository.findAll(Sort.by("id"))) {
                Row row = heatmap.createRow(categoryRow++);
                row.createCell(0).setCellValue(category.getName());
                Map<LocalDate, BigDecimal> amounts = heat.getOrDefault(category.getId(), Map.of());
                for (int i = 0; i < days; i++) {
                    Cell cell = row.createCell(i + 1);
                    cell.setCellValue(amounts.getOrDefault(from.plusDays(i), BigDecimal.ZERO).doubleValue());
                    cell.setCellStyle(money);
                }
            }
            if (categoryRow > 1) {
                SheetConditionalFormatting formatting = heatmap.getSheetConditionalFormatting();
                ConditionalFormattingRule rule = formatting.createConditionalFormattingColorScaleRule();
                ColorScaleFormatting scale = rule.getColorScaleFormatting();
                scale.getThresholds()[0].setRangeType(ConditionalFormattingThreshold.RangeType.MIN);
                scale.getThresholds()[1].setRangeType(ConditionalFormattingThreshold.RangeType.PERCENTILE);
                scale.getThresholds()[1].setValue(50.0);
                scale.getThresholds()[2].setRangeType(ConditionalFormattingThreshold.RangeType.MAX);
                scale.setColors(new Color[] {
                        new XSSFColor(new byte[] {(byte) 248, (byte) 105, (byte) 107}, null),
                        new XSSFColor(new byte[] {(byte) 255, (byte) 235, (byte) 132}, null),
                        new XSSFColor(new byte[] {99, (byte) 190, 123}, null)
                });
                formatting.addConditionalFormatting(new CellRangeAddress[] {
                        new CellRangeAddress(1, categoryRow - 1, 1, days)
                }, rule);
            }
            heatmap.setColumnWidth(0, 24 * 256);
            heatmap.createFreezePane(1, 1);
            workbook.write(output);
            return output.toByteArray();
        }
    }

    private record RevenueKey(LocalDate date, Store store, Category category) {
    }
}
