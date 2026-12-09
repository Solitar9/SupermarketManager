package com.src.Service.Impl;

import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Repository.Impl.StockLotRepository;
import com.src.Entity.ImportReceiptItem;
import com.src.Entity.Product;
import com.src.Entity.StockLot;
import com.src.Service.Base.BaseService;
import com.src.Service.Interface.StockLotService;
import java.math.BigDecimal;
import java.time.LocalDate;

public class StockLotServiceImpl extends BaseService implements StockLotService {
    private final StockLotRepository stockLotRepository;

    public StockLotServiceImpl(SpDbContext db, StockLotRepository stockLotRepository) {
        super(db);
        this.stockLotRepository = stockLotRepository;
    }

    // Thêm lô mới
    @Override
    public void receive(Product product, int quantity, BigDecimal importPrice, LocalDate expiryDate, ImportReceiptItem receiptItem) {
        db.runInTransaction(() -> {
            StockLot lot = new StockLot();
            lot.setProduct(product);
            lot.setRemainingQuantity(quantity);
            lot.setImportPrice(importPrice);
            lot.setExpiryDate(expiryDate);
            lot.setReceiptItem(receiptItem);
            stockLotRepository.save(lot);
        });
    }

    // Trừ lần lượt từng lô cho đủ số lượng
    @Override
    public BigDecimal consume(Long productId, int quantity) {
        return db.inTransaction(() -> {
            int left = quantity;
            BigDecimal cost = BigDecimal.ZERO;
            for (StockLot lot : stockLotRepository.findAvailable(productId)) {
                if (left == 0) {
                    break;
                }
                int taken = Math.min(left, lot.getRemainingQuantity());
                lot.setRemainingQuantity(lot.getRemainingQuantity() - taken);
                cost = cost.add(lot.getImportPrice().multiply(BigDecimal.valueOf(taken)));
                left -= taken;
            }
            return cost;
        });
    }
}
