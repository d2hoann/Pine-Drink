package com.hoandev.pinedrink.repository.custom.Impl;

import com.hoandev.pinedrink.entity.dto.response.Product.ProductSummaryResponse;
import com.hoandev.pinedrink.repository.custom.ProductRepositoryCustom;
import com.hoandev.pinedrink.repository.result.ProductCatalogResult;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import jakarta.persistence.TypedQuery;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.support.PageableExecutionUtils;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static com.hoandev.pinedrink.repository.ProductRepository.SUMMARY_FROM;
import static com.hoandev.pinedrink.repository.ProductRepository.SUMMARY_SELECT;

/**
 * Cài đặt các truy vấn mở rộng cho sản phẩm.
 */
@Repository
public class ProductRepositoryCustomImpl implements ProductRepositoryCustom {
    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Page<ProductSummaryResponse> searchProductPicker(
            String query, String categoryId, String status, Pageable pageable) {
        StringBuilder from = new StringBuilder(SUMMARY_FROM).append("WHERE 1 = 1");
        Map<String, String> parameters = new LinkedHashMap<>();
        if (StringUtils.hasText(categoryId)) {
            from.append(" AND c.id = :categoryId");
            parameters.put("categoryId", categoryId);
        }
        if (StringUtils.hasText(status)) {
            from.append(" AND p.status = :status");
            parameters.put("status", status);
        }
        if (StringUtils.hasText(query)) {
            String normalized = Normalizer.normalize(query.toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                    .replaceAll("[\u0300-\u036f]", "").replace('đ', 'd').strip();
            for (String term : normalized.split("(?U)\\s+")) {
                if (term.isEmpty()) {
                    continue;
                }
                String param = "term" + parameters.size();
                from.append(" AND replace(lower(concat(p.name, ' ', p.code, ' ', c.name)), 'đ', 'd') LIKE :")
                        .append(param).append(" ESCAPE '!'");
                parameters.put(param, "%" + term.replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%");
            }
        }

        TypedQuery<ProductSummaryResponse> dataQuery = entityManager.createQuery(
                SUMMARY_SELECT + from + " ORDER BY p.createdAt DESC, p.id DESC", ProductSummaryResponse.class);
        parameters.forEach(dataQuery::setParameter);
        List<ProductSummaryResponse> rows = dataQuery
                .setFirstResult(Math.toIntExact(pageable.getOffset()))
                .setMaxResults(pageable.getPageSize())
                .getResultList();
        return PageableExecutionUtils.getPage(rows, pageable, () -> {
            TypedQuery<Long> countQuery = entityManager.createQuery("SELECT count(p)" + from, Long.class);
            parameters.forEach(countQuery::setParameter);
            return countQuery.getSingleResult();
        });
    }

    /** {@inheritDoc} */
    @Override
    @SuppressWarnings("unchecked")
    public List<ProductCatalogResult> findProductCatalogReport(
            String status, String categoryId, LocalDateTime fromDate, LocalDateTime toDate) {
        Query query = entityManager.createNativeQuery("""
                SELECT
                    p.code AS productCode,
                    p.name AS productName,
                    c.name AS categoryName,
                    p.base_price AS basePrice,
                    p.status AS status,
                    p.preparation_minutes AS preparationMinutes,
                    p.is_featured AS featured,
                    p.is_best_seller AS bestSeller,
                    GROUP_CONCAT(
                        CASE
                            WHEN pv.id IS NULL THEN NULL
                            ELSE CONCAT(pv.variant_name, ' (+', FORMAT(pv.price_delta, 0, 'vi_VN'), ' đ)')
                        END
                        ORDER BY pv.display_order ASC, pv.variant_name ASC
                        SEPARATOR ', '
                    ) AS variants,
                    p.created_at AS createdAt
                FROM pr_product p
                JOIN pr_category c ON c.id = p.category_id
                LEFT JOIN pr_product_variant pv ON pv.product_id = p.id
                WHERE (:status IS NULL OR p.status = :status)
                    AND (:categoryId IS NULL OR p.category_id = :categoryId)
                    AND (:fromDate IS NULL OR p.created_at >= :fromDate)
                    AND (:toDate IS NULL OR p.created_at < :toDate)
                GROUP BY p.id, p.code, p.name, c.name, p.base_price, p.status,
                    p.preparation_minutes, p.is_featured, p.is_best_seller, p.created_at
                ORDER BY c.display_order ASC, c.name ASC, p.name ASC
                """, "ProductCatalogResultMapping");
        query.setParameter("status", status);
        query.setParameter("categoryId", categoryId);
        query.setParameter("fromDate", fromDate);
        query.setParameter("toDate", toDate);
        return query.getResultList();
    }
}
