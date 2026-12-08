package com.src.DbContext.Repository.Impl;

import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Repository.Base.BaseRepository;
import com.src.Dto.Request.StockAdjustment.GetPagingStockAdjustmentRequestDto;
import com.src.Entity.Product;
import com.src.Entity.StockAdjustment;
import com.src.Shared.HttpRequest.BaseRequest.PagingExtension;
import jakarta.persistence.TypedQuery;
import java.util.List;

public class StockAdjustmentRepository extends BaseRepository<StockAdjustment> {

    // Điều kiện lọc dùng chung cho lấy danh sách và đếm
    private static final String PAGING_WHERE =
            " WHERE (:productId IS NULL OR sa.product.id = :productId)"
                    + " AND (:keyword IS NULL OR LOWER(sa.product.code) LIKE :keyword"
                    + " OR LOWER(sa.product.name) LIKE :keyword OR LOWER(sa.reason) LIKE :keyword)";

    public StockAdjustmentRepository(SpDbContext db) {
        super(db, StockAdjustment.class);
    }

    // Lịch sử điều chỉnh có lọc + phân trang, kèm mặt hàng và người điều chỉnh
    public List<StockAdjustment> findPaging(GetPagingStockAdjustmentRequestDto dto) {
        String keyword = dto.getKeyword() == null ? null : "%" + dto.getKeyword().toLowerCase() + "%";
        TypedQuery<StockAdjustment> query = db.entityManager()
                .createQuery("SELECT sa FROM StockAdjustment sa JOIN FETCH sa.product LEFT JOIN FETCH sa.createdBy"
                        + PAGING_WHERE + " ORDER BY sa.id DESC", StockAdjustment.class)
                .setParameter("productId", dto.getProductId())
                .setParameter("keyword", keyword);
        return PagingExtension.paging(query, dto).getResultList();
    }

    // Đếm số bản ghi khớp điều kiện lọc
    public long countPaging(GetPagingStockAdjustmentRequestDto dto) {
        String keyword = dto.getKeyword() == null ? null : "%" + dto.getKeyword().toLowerCase() + "%";
        return db.entityManager()
                .createQuery("SELECT COUNT(sa) FROM StockAdjustment sa" + PAGING_WHERE, Long.class)
                .setParameter("productId", dto.getProductId())
                .setParameter("keyword", keyword)
                .getSingleResult();
    }

    // Mặt hàng đã từng được điều chỉnh tồn chưa
    public boolean existsByProduct(Product product) {
        return db.entityManager()
                .createQuery("SELECT COUNT(sa) FROM StockAdjustment sa WHERE sa.product = :product", Long.class)
                .setParameter("product", product)
                .getSingleResult() > 0;
    }
}
