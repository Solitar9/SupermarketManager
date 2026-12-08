package com.src.Dto.Response.Dashboard;

import java.util.ArrayList;
import java.util.List;

// Cảnh báo kho
public class GetStockAlertResponseDto {
    private List<LowStockResponseDto> lowStock = new ArrayList<>();
    private List<StockLotAlertResponseDto> expiring = new ArrayList<>();
    private List<StockLotAlertResponseDto> oldStock = new ArrayList<>();

    public List<LowStockResponseDto> getLowStock() {
        return lowStock;
    }

    public void setLowStock(List<LowStockResponseDto> lowStock) {
        this.lowStock = lowStock;
    }

    public List<StockLotAlertResponseDto> getExpiring() {
        return expiring;
    }

    public void setExpiring(List<StockLotAlertResponseDto> expiring) {
        this.expiring = expiring;
    }

    public List<StockLotAlertResponseDto> getOldStock() {
        return oldStock;
    }

    public void setOldStock(List<StockLotAlertResponseDto> oldStock) {
        this.oldStock = oldStock;
    }
}
