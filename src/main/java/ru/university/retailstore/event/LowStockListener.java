package ru.university.retailstore.event;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@Slf4j
public class LowStockListener {
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void warn(LowStockEvent event) {
        log.warn("Малый остаток: товар {} ({}), магазин {}, осталось {} шт.",
                event.productId(), event.title(), event.storeId(), event.quantity());
    }
}
