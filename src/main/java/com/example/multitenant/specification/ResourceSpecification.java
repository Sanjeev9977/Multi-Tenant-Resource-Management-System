package com.example.multitenant.specification;

import com.example.multitenant.entity.Resource;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

public class ResourceSpecification {

    public static Specification<Resource> filter(String name, Long ownerId, String tenantId) {
        return (root, query, cb) -> {
            Predicate predicate = cb.conjunction();

            // Tenant filter (always required)
            if (tenantId != null) {
                predicate = cb.and(predicate, cb.equal(root.get("tenantId"), tenantId));
            }

            // Exclude deleted
            predicate = cb.and(predicate, cb.isFalse(root.get("deleted")));

            // Optional name filter (LIKE %name%)
            if (name != null && !name.isEmpty()) {
                predicate = cb.and(predicate, cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%"));
            }

            // Optional owner filter
            if (ownerId != null) {
                predicate = cb.and(predicate, cb.equal(root.get("owner").get("id"), ownerId));
            }

            return predicate;
        };
    }
}
