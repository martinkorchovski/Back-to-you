package com.backtoyou.repository.specification;

import com.backtoyou.model.domain.Role;
import com.backtoyou.model.domain.User;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

public final class UserSpecifications {

    private UserSpecifications() {
    }

    public static Specification<User> fromFilter(Role role, String keyword) {
        List<Specification<User>> specs = new ArrayList<>();

        if (role != null) {
            specs.add((root, query, cb) -> cb.equal(root.get("role"), role));
        }

        if (StringUtils.hasText(keyword)) {
            String pattern = "%" + escapeLike(keyword.trim().toLowerCase()) + "%";
            specs.add((root, query, cb) -> cb.or(
                    cb.like(cb.lower(root.<String>get("email")), pattern, '\\'),
                    cb.like(cb.lower(root.<String>get("fullName")), pattern, '\\')
            ));
        }

        return Specification.allOf(specs);
    }

    private static String escapeLike(String value) {
        return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}