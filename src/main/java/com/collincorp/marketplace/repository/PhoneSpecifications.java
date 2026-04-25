package com.collincorp.marketplace.repository;

import com.collincorp.marketplace.entity.Phone;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

public final class PhoneSpecifications {

    private PhoneSpecifications() {
    }

    public static Specification<Phone> notDeleted() {
        return (root, query, cb) -> cb.isFalse(root.get("deleted"));
    }

    public static Specification<Phone> brandContains(String brand) {
        return (root, query, cb) ->
                brand == null || brand.isBlank()
                        ? cb.conjunction()
                        : cb.like(cb.lower(root.get("brand")), "%" + brand.toLowerCase() + "%");
    }

    public static Specification<Phone> conditionEquals(String condition) {
        return (root, query, cb) ->
                condition == null || condition.isBlank()
                        ? cb.conjunction()
                        : cb.equal(cb.lower(root.get("condition")), condition.toLowerCase());
    }

    public static Specification<Phone> priceGte(BigDecimal minPrice) {
        return (root, query, cb) ->
                minPrice == null ? cb.conjunction() : cb.greaterThanOrEqualTo(root.get("price"), minPrice);
    }

    public static Specification<Phone> priceLte(BigDecimal maxPrice) {
        return (root, query, cb) ->
                maxPrice == null ? cb.conjunction() : cb.lessThanOrEqualTo(root.get("price"), maxPrice);
    }
}
