package com.src.DbContext.Repository.Impl;

import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Repository.Base.BaseRepository;
import com.src.Dto.Request.Product.GetPagingProductRequestDto;
import com.src.Entity.Product;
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
        TypedQuery<Product> query = db.entityManager()
                .createQuery(
                        "SELECT p FROM Product p JOIN FETCH p.category c"
                                + " WHERE (:keyword IS NULL OR LOWER(p.code) LIKE :keyword OR LOWER(p.name) LIKE :keyword)"
                                + " AND (:categoryId IS NULL OR p.category.id = :categoryId)"
                                + " AND (:active IS NULL OR p.active = :active)"
                                + " ORDER BY p.id DESC",
                        Product.class)
                .setParameter("keyword", keyword)
                .setParameter("categoryId", dto.getCategoryId())
                .setParameter("active", dto.getActive());
        return PagingExtension.paging(query, dto).getResultList();
    }

    // Đếm tổng số mặt hàng khớp điều kiện lọc để FE tính số trang
    public long countPaging(GetPagingProductRequestDto dto) {
        String keyword = dto.getKeyword() == null ? null : "%" + dto.getKeyword().toLowerCase() + "%";
        return db.entityManager()
                .createQuery(
                        "SELECT COUNT(p) FROM Product p"
                                + " WHERE (:keyword IS NULL OR LOWER(p.code) LIKE :keyword OR LOWER(p.name) LIKE :keyword)"
                                + " AND (:categoryId IS NULL OR p.category.id = :categoryId)"
                                + " AND (:active IS NULL OR p.active = :active)",
                        Long.class)
                .setParameter("keyword", keyword)
                .setParameter("categoryId", dto.getCategoryId())
                .setParameter("active", dto.getActive())
                .getSingleResult();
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
