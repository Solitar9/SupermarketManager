package com.src.DbContext.Repository.Impl;

import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Repository.Base.BaseRepository;
import com.src.Dto.Request.StockAdjustment.GetPagingStockAdjustmentRequestDto; // đổi đúng tên class Request DTO của bạn
import com.src.Entity.StockAdjustment;
import com.src.Shared.HttpRequest.BaseRequest.PagingExtension;
import jakarta.persistence.TypedQuery;
import java.util.List;
import com.src.Dto.Request.StockAdjustment.GetPagingStockAdjustmentRequestDto;
import com.src.Entity.StockAdjustment;
import com.src.Shared.HttpRequest.BaseRequest.PagingExtension;
import jakarta.persistence.TypedQuery;
import java.util.List;
import com.src.Entity.Product;
import com.src.Entity.StockAdjustment;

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
    // Lấy lịch sử điều chỉnh tồn có lọc + phân trang, JOIN FETCH product và createdBy để tránh N+1 query
    public List<StockAdjustment> findPaging(GetPagingStockAdjustmentRequestDto dto) {
        String keyword = dto.getKeyword() == null ? null : "%" + dto.getKeyword().toLowerCase() + "%";
        TypedQuery<StockAdjustment> query = db.entityManager()
                .createQuery(
                        "SELECT sa FROM StockAdjustment sa JOIN FETCH sa.product LEFT JOIN FETCH sa.createdBy"
                                + " WHERE (:productId IS NULL OR sa.product.id = :productId)"
                                + " AND (:keyword IS NULL OR LOWER(sa.product.code) LIKE :keyword"
                                + " OR LOWER(sa.product.name) LIKE :keyword OR LOWER(sa.reason) LIKE :keyword)" + " ORDER BY sa.id DESC",
                        StockAdjustment.class)
                .setParameter("productId", dto.getProductId())
                .setParameter("keyword", keyword);
        return PagingExtension.paging(query, dto).getResultList();
    }

    // Đếm tổng số bản ghi khớp điều kiện lọc để FE tính số trang
    public long countPaging(GetPagingStockAdjustmentRequestDto dto) {
        String keyword = dto.getKeyword() == null ? null : "%" + dto.getKeyword().toLowerCase() + "%";
        return db.entityManager()
                .createQuery("SELECT COUNT(sa) FROM StockAdjustment sa" + " WHERE (:productId IS NULL OR sa.product.id = :productId)"
                        + " AND (:keyword IS NULL OR LOWER(sa.product.code) LIKE :keyword"
                        + " OR LOWER(sa.product.name) LIKE :keyword OR LOWER(sa.reason) LIKE :keyword)", Long.class)
                .setParameter("productId", dto.getProductId())
                .setParameter("keyword", keyword)
                .getSingleResult();
    }
    //Truy vấn kiểm tra có điều chỉnh tồn kho nào thuộc về sản phẩm hay không
    public boolean isStockAdjusmentBelongToProduct(Product product) {
        return db.entityManager()
                .createQuery("SELECT COUNT(s) FROM StockAdjustment s WHERE s.product = :product", Long.class)
                .setParameter("product", product)
                .getSingleResult() > 0;
    }
}
