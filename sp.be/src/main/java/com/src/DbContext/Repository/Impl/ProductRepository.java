package com.src.DbContext.Repository.Impl;

import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Repository.Base.BaseRepository;
import com.src.Dto.Request.Product.GetPagingProductRequestDto;
import com.src.Entity.Product;
import com.src.Shared.Constant.ProductTag;
import com.src.Shared.HttpRequest.BaseRequest.PagingExtension;
import jakarta.persistence.TypedQuery;

import java.util.List;

public class ProductRepository extends BaseRepository<Product> {

    public ProductRepository(SpDbContext db) {
        super(db, Product.class);
    }

    // Lấy danh sách mặt hàng có lọc + phân trang, JOIN FETCH category để tránh N+1 query
    public List<Product> findPaging(GetPagingProductRequestDto dto) {
        String keyword = dto.getKeyword() == null ? null : "%" + dto.getKeyword().toLowerCase() + "%";
        // Chỉ thêm điều kiện tag khi có lọc, vì MEMBER OF không nhận tham số null
        String tagFilter = dto.getTag() == null ? "" : " AND :tag MEMBER OF p.tags";
        TypedQuery<Product> query = db.entityManager()
                .createQuery(
                        "SELECT p FROM Product p JOIN FETCH p.category c"
                                + " WHERE (:keyword IS NULL OR LOWER(p.code) LIKE :keyword OR LOWER(p.name) LIKE :keyword)"
                                + " AND (:categoryId IS NULL OR p.category.id = :categoryId)"
                                + " AND (:active IS NULL OR p.active = :active)"
                                + tagFilter
                                + " ORDER BY p.id DESC",
                        Product.class)
                .setParameter("keyword", keyword)
                .setParameter("categoryId", dto.getCategoryId())
                .setParameter("active", dto.getActive());
        if (dto.getTag() != null) {
            query.setParameter("tag", ProductTag.parse(dto.getTag()));
        }
        return PagingExtension.paging(query, dto).getResultList();
    }

    // Đếm tổng số mặt hàng khớp điều kiện lọc để FE tính số trang
    public long countPaging(GetPagingProductRequestDto dto) {
        String keyword = dto.getKeyword() == null ? null : "%" + dto.getKeyword().toLowerCase() + "%";
        String tagFilter = dto.getTag() == null ? "" : " AND :tag MEMBER OF p.tags";
        TypedQuery<Long> query = db.entityManager()
                .createQuery(
                        "SELECT COUNT(p) FROM Product p"
                                + " WHERE (:keyword IS NULL OR LOWER(p.code) LIKE :keyword OR LOWER(p.name) LIKE :keyword)"
                                + " AND (:categoryId IS NULL OR p.category.id = :categoryId)"
                                + " AND (:active IS NULL OR p.active = :active)"
                                + tagFilter,
                        Long.class)
                .setParameter("keyword", keyword)
                .setParameter("categoryId", dto.getCategoryId())
                .setParameter("active", dto.getActive());
        if (dto.getTag() != null) {
            query.setParameter("tag", ProductTag.parse(dto.getTag()));
        }
        return query.getSingleResult();
    }

    //Truy vấn kiểm tra mã định danh sản phẩm có trùng hay không
    public boolean productExistByCode(String code, Long id) {
        String jpql = "SELECT COUNT(p) FROM Product p WHERE LOWER(p.code) = LOWER(:code)"
                + (id != null ? " AND p.id <> :id" : "");
        TypedQuery<Long> query = db.entityManager().createQuery(jpql, Long.class)
                .setParameter("code", code);
        if(id != null) {
            query.setParameter("id", id);
        }
        return query.getSingleResult() > 0;
    }

    // Mọi mặt hàng xếp theo mã, dùng cho thống kê
    public List<Product> findAllOrderByCode() {
        return db.entityManager()
                .createQuery("SELECT p FROM Product p ORDER BY p.code", Product.class)
                .getResultList();
    }

    // Mặt hàng đang bán có tồn dưới ngưỡng, ít nhất đứng trước
    public List<Product> findLowStock(int threshold) {
        return db.entityManager()
                .createQuery("SELECT p FROM Product p WHERE p.active = true AND p.stockQuantity < :threshold ORDER BY p.stockQuantity, p.code", Product.class)
                .setParameter("threshold", threshold)
                .getResultList();
    }

    //Truy vấn xóa mặt hàng bằng Id
    public void deleteById(Long id) {
        db.entityManager()
                .createQuery("DELETE FROM Product p WHERE p.id = :id")
                .setParameter("id", id)
                .executeUpdate();
    }

}
