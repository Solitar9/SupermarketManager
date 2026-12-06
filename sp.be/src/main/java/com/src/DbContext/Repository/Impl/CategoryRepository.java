package com.src.DbContext.Repository.Impl;

import com.src.DbContext.Persistence.Db.SpDbContext;
import com.src.DbContext.Repository.Base.BaseRepository;
import com.src.Dto.Request.Category.GetPagingCategoryRequestDto;
import com.src.Entity.Category;
import com.src.Entity.ProductImage;
import com.src.Shared.HttpRequest.BaseRequest.PagingExtension;
import jakarta.persistence.TypedQuery;

import java.util.List;

public class CategoryRepository extends BaseRepository<Category> {
    public CategoryRepository(SpDbContext db){
        super(db,Category.class);
    }
    // Kiểm tra tên đã được danh mục khác dùng chưa (không phân biệt hoa thường).
    // id = null khi thêm mới; khi sửa truyền id của chính nó để bỏ qua chính nó.
    // Chỉ ghép điều kiện id khi có id: so sánh "c.id <> NULL" trong SQL luôn ra UNKNOWN nên sẽ không đếm được dòng nào
    public boolean existsByName(String name, Long id) {
        String jpql = "SELECT COUNT(c) FROM Category c WHERE LOWER(c.name) = LOWER(:name)"
                + (id != null ? " AND c.id <> :id" : "");
        TypedQuery<Long> query = db.entityManager().createQuery(jpql, Long.class)
                .setParameter("name", name);
        if (id != null) {
            query.setParameter("id", id);
        }
        return query.getSingleResult() > 0;
    }
    //Lấy danh sách danh mục
    public List<Category> findPaging(GetPagingCategoryRequestDto dto) {
        boolean hasKeyword = dto.getKeyword() != null && !dto.getKeyword().isEmpty();
        String paging = "SELECT c FROM Category c" + (hasKeyword ? " WHERE LOWER(c.name) LIKE :keyword" : "") + " ORDER BY c.id ASC";
        TypedQuery<Category> query = db.entityManager().createQuery(paging, Category.class);
        if(hasKeyword) {
            query.setParameter("keyword" , "%" + dto.getKeyword().toLowerCase() + "%");
        }
        return PagingExtension.paging(query, dto).getResultList();
    }

    //Tìm các danh mục có cùng tên với Keyword
    public long countPaging(GetPagingCategoryRequestDto dto) {
        boolean hasKeyword = dto.getKeyword() != null && !dto.getKeyword().isEmpty();
        String paging = "SELECT COUNT(c) FROM Category c" + (hasKeyword ? "WHERE LOWER(c.name) LIKE :keyword" : "");
        TypedQuery<Long> query = db.entityManager().createQuery(paging, Long.class);
        if(hasKeyword) {
            query.setParameter("keyword" , "%" + dto.getKeyword().toLowerCase() + "%");
        }
        return query.getSingleResult();
    }
    //Kiểm tra xem danh mục có còn sản phẩm hay không
    public boolean isCategoryUnempty(long id) {
        long count = db.entityManager()
                .createQuery("SELECT COUNT(p) FROM Product p WHERE p.category.id = :categoryId",
                        Long.class)
                .setParameter("categoryId", id)
                .getSingleResult();
        return count > 0;
    }

    //Xóa danh mục
    public void deleteCategoryById(long id) {
        db.entityManager().createQuery("DELETE FROM Category c WHERE c.id = :id")
                .setParameter("id", id)
                .executeUpdate();
    }
    // Lấy danh sách ảnh của các mặt hàng thuộc danh mục theo categoryId
    public List<ProductImage> findImagesByCategoryId(Long categoryId) {
        return db.entityManager()
                .createQuery(
                        "SELECT img FROM ProductImage img"
                                + " WHERE img.product.category.id = :categoryId"
                                + " ORDER BY img.id ASC",
                        ProductImage.class
                )
                .setParameter("categoryId", categoryId)
                .getResultList();
    }

}
