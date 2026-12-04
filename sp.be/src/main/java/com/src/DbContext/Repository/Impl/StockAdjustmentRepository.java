package com.src.DbContext.Repository.Impl;

import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Repository.Base.BaseRepository;
import com.src.Dto.Request.StockAdjustment.GetPagingStockAdjustmentRequestDto; // đổi đúng tên class Request DTO của bạn
import com.src.Entity.StockAdjustment;
import com.src.Shared.HttpRequest.BaseRequest.PagingExtension;
import jakarta.persistence.TypedQuery;

import java.util.List;

public class StockAdjustmentRepository extends BaseRepository<StockAdjustment> {

    private static final String PAGING_WHERE =
            " WHERE (:productId IS NULL OR sa.product.id = :productId)";

    public StockAdjustmentRepository(SpDbContext db) {
        super(db, StockAdjustment.class);
    }

    public List<StockAdjustment> findPaging(GetPagingStockAdjustmentRequestDto dto) {
        TypedQuery<StockAdjustment> query = db.entityManager()
                .createQuery(
                        "SELECT sa FROM StockAdjustment sa"
                                + " JOIN FETCH sa.product p"
                                + " JOIN FETCH sa.createdBy u"
                                + PAGING_WHERE
                                + " ORDER BY sa.id DESC",
                        StockAdjustment.class
                )
                .setParameter("productId", dto.getProductId());

        return PagingExtension.paging(query, dto).getResultList();
    }

    public long countPaging(GetPagingStockAdjustmentRequestDto dto) {
        return db.entityManager()
                .createQuery("SELECT COUNT(sa) FROM StockAdjustment sa" + PAGING_WHERE, Long.class)
                .setParameter("productId", dto.getProductId())
                .getSingleResult();
    }
}