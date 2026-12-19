package com.hoandev.pinedrink.repository;

import com.hoandev.pinedrink.entity.dto.response.Product.ProductSummaryResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.util.UUID;
import java.util.stream.Stream;

import static java.util.Comparator.reverseOrder;
import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class ProductPickerSearchTest {
    @Autowired private ProductRepository products;
    @Autowired private JdbcTemplate jdbc;

    @Test
    void searchesNameCodeAndCategoryAcrossPagesWithStableOrdering() {
        String categoryId = UUID.randomUUID().toString();
        String marker = "PK" + categoryId.substring(0, 8);
        jdbc.update("INSERT INTO pr_category(id, code, name) VALUES (?, ?, ?)",
                categoryId, marker, "Đồ uống " + marker);
        String activeId = addProduct(categoryId, marker + "-A", "ACTIVE");
        String inactiveId = addProduct(categoryId, marker + "-B", "INACTIVE");

        String query = marker + " uong tra do";
        var first = products.searchProductPicker(query, null, null, PageRequest.of(0, 1));
        var second = products.searchProductPicker(query, null, null, PageRequest.of(1, 1));

        assertThat(first.getTotalElements()).isEqualTo(2);
        assertThat(first.hasNext()).isTrue();
        assertThat(second.isLast()).isTrue();
        assertThat(Stream.concat(first.stream(), second.stream()).map(ProductSummaryResponse::getId))
                .containsExactlyElementsOf(Stream.of(activeId, inactiveId).sorted(reverseOrder()).toList());

        assertThat(products.searchProductPicker("uong " + marker + "-B", categoryId, "INACTIVE", PageRequest.of(0, 20)))
                .extracting(ProductSummaryResponse::getId).containsExactly(inactiveId);
        assertThat(products.searchProductPicker(query + " %", null, null, PageRequest.of(0, 20))).isEmpty();
        assertThat(products.searchProductSummaries(query, null, null, PageRequest.of(0, 20))).isEmpty();
    }

    @Test
    void includesDescriptionsInCatalogAndPickerSummaries() {
        String categoryId = UUID.randomUUID().toString();
        String code = "DESC" + categoryId.substring(0, 8);
        jdbc.update("INSERT INTO pr_category(id, code, name) VALUES (?, ?, ?)",
                categoryId, code, "Coffee");
        String id = addProduct(categoryId, code, "ACTIVE");
        String description = "Cà phê thơm dịu, cho một chút thư giãn trong ngày.";
        jdbc.update("UPDATE pr_product SET description = ? WHERE id = ?", description, id);

        var catalog = products.searchProductSummaries(code, categoryId, "ACTIVE", PageRequest.of(0, 20));
        var picker = products.searchProductPicker(code, categoryId, "ACTIVE", PageRequest.of(0, 20));
        assertThat(catalog).singleElement().satisfies(product -> {
            assertThat(product.getId()).isEqualTo(id);
            assertThat(product.getDescription()).isEqualTo(description);
        });
        assertThat(picker).singleElement().satisfies(product ->
                assertThat(product.getDescription()).isEqualTo(description));
    }

    private String addProduct(String categoryId, String code, String status) {
        String id = UUID.randomUUID().toString();
        jdbc.update("""
                INSERT INTO pr_product(id, category_id, code, name, base_price, status, created_at)
                VALUES (?, ?, ?, 'Trà đá', 25000, ?, '2020-01-01 00:00:00')
                """, id, categoryId, code, status);
        return id;
    }
}
