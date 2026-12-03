package com.src.DbContext.Repository.Impl;

import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Repository.Base.BaseRepository;
import com.src.Dto.Request.Product.GetPagingProductRequestDto;
import com.src.Entity.Product;
import com.src.Shared.HttpRequest.BaseRequest.PagingExtension;
import jakarta.persistence.TypedQuery;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProductRepository extends BaseRepository<Product> {
    public ProductRepository(SpDbContext db) {
        super(db, Product.class);
    }

    // Lấy danh sách mặt hàng có lọc + phân trang, JOIN FETCH category để tránh N+1 query
    public List<Product> findPaging(GetPagingProductRequestDto dto) {
        StringBuilder jpql = new StringBuilder("SELECT p FROM Product p JOIN FETCH p.category c");
        appendWhere(jpql, dto);
        jpql.append(" ORDER BY p.id DESC");
        TypedQuery<Product> query = db.entityManager().createQuery(jpql.toString(), Product.class);
        bindParams(query, dto);
        return PagingExtension.paging(query, dto).getResultList();
    }

    // Đếm tổng số mặt hàng khớp điều kiện lọc để FE tính số trang
    public long countPaging(GetPagingProductRequestDto dto) {
        StringBuilder jpql = new StringBuilder("SELECT COUNT(p) FROM Product p");
        appendWhere(jpql, dto);
        TypedQuery<Long> query = db.entityManager().createQuery(jpql.toString(), Long.class);
        bindParams(query, dto);
        return query.getSingleResult();
    }

    // Lấy ảnh đại diện (sortOrder nhỏ nhất) cho toàn bộ danh sách productIds trong 1 query
    public Map<Long, String> findThumbnailKeys(List<Long> productIds) {
        Map<Long, String> thumbnails = new HashMap<>();
        if (productIds == null || productIds.isEmpty()) {
            return thumbnails;
        }
        List<Object[]> rows = db.entityManager()
                .createQuery(
                        "SELECT pi.product.id, pi.objectKey FROM ProductImage pi "
                                + "WHERE pi.product.id IN :productIds "
                                + "ORDER BY pi.sortOrder ASC, pi.id ASC",
                        Object[].class)
                .setParameter("productIds", productIds)
                .getResultList();
        for (Object[] row : rows) {
            thumbnails.putIfAbsent((Long) row[0], (String) row[1]);
        }
        return thumbnails;
    }

    private void appendWhere(StringBuilder jpql, GetPagingProductRequestDto dto) {
        StringBuilder conditions = new StringBuilder();
        if (hasKeyword(dto)) {
            appendCondition(conditions, "(LOWER(p.code) LIKE :keyword OR LOWER(p.name) LIKE :keyword)");
        }
        if (dto.getCategoryId() != null) {
            appendCondition(conditions, "p.category.id = :categoryId");
        }
        if (dto.getActive() != null) {
            appendCondition(conditions, "p.active = :active");
        }
        if (!conditions.isEmpty()) {
            jpql.append(" WHERE ").append(conditions);
        }
    }

    private void appendCondition(StringBuilder conditions, String condition) {
        if (!conditions.isEmpty()) {
            conditions.append(" AND ");
        }
        conditions.append(condition);
    }

    private void bindParams(TypedQuery<?> query, GetPagingProductRequestDto dto) {
        if (hasKeyword(dto)) {
            query.setParameter("keyword", "%" + dto.getKeyword().toLowerCase() + "%");
        }
        if (dto.getCategoryId() != null) {
            query.setParameter("categoryId", dto.getCategoryId());
        }
        if (dto.getActive() != null) {
            query.setParameter("active", dto.getActive());
        }
    }

    private boolean hasKeyword(GetPagingProductRequestDto dto) {
        return dto.getKeyword() != null && !dto.getKeyword().isBlank();
    }

    //Truy vấn kiểm tra mã định danh sản phẩm có trùng hay không
    public boolean productExistByCode(String code, Long id) {
        String jpql = "SELECT COUNT(p) FROM Product p WHERE p.code = :code"
                + (id != null ? " AND p.id <> :id" : "");
        TypedQuery<Long> query = db.entityManager().createQuery(jpql, Long.class)
                .setParameter("code", code);
        if(id != null) {
            query.setParameter("id", id);
        }
        return query.getSingleResult() > 0;
    }

    //Kiểm tra danh mục có tồn tại hay không thì sử dụng findById() trong BaseRepository

    //Truy vấn kiểm tra tên sản phẩm có trùng hay không
    public boolean productExistByName(String name, Long id) {
        String jpql = "SELECT COUNT(p) FROM Product p WHERE LOWER(p.name) = LOWER(:name)"
                + (id != null ? " AND p.id <> :id" : "");
        TypedQuery<Long> query = db.entityManager().createQuery(jpql, Long.class)
                .setParameter("name", name);
        if(id != null) {
            query.setParameter("id", id);
        }
        return query.getSingleResult() > 0;
    }

    //Truy vấn kiểm tra mặt hàng có còn sản phẩm trong kho hay không
    public boolean existedProductInStock(Long id) {
        return db.entityManager()
                .createQuery("SELECT COUNT(p) FROM Product p WHERE p.id = :id AND p.stockQuantity > 0", Long.class)
                .setParameter("id", id)
                .getSingleResult() > 0;
    }

    //Truy vấn kiểm tra mặt hàng có ở trạng thái active = true (trạng thái đang kinh doanh) hay không
    public boolean productIsActive(Long id) {
        return db.entityManager()
                .createQuery("SELECT COUNT(p) FROM Product p WHERE p.id = :id AND p.active = true", Long.class)
                .setParameter("id", id)
                .getSingleResult() > 0;
    }

    //Truy vấn xóa mặt hàng bằng Id
    public void deleteById(Long id) {
        db.entityManager()
                .createQuery("DELETE FROM Product p WHERE p.id = :id")
                .setParameter("id", id)
                .executeUpdate();
    }

}
