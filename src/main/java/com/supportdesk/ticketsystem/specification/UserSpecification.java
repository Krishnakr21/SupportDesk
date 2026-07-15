package com.supportdesk.ticketsystem.specification;

import com.supportdesk.ticketsystem.dto.request.User.UserSearchCriteria;
import com.supportdesk.ticketsystem.model.User;
import com.supportdesk.ticketsystem.model.enums.Role;
import com.supportdesk.ticketsystem.model.enums.UserStatus;
import org.springframework.data.jpa.domain.Specification;

public class UserSpecification {

    public static Specification<User> build(UserSearchCriteria c) {

        return (root, query, cb) -> {
            var predicates = cb.conjunction();

            // keyword (name or email)
            if (c.getKeyword() != null && !c.getKeyword().isBlank()) {
                String like = "%" + c.getKeyword().toLowerCase() + "%";
                predicates = cb.and(predicates,
                        cb.or(
                                cb.like(cb.lower(root.get("fullName")), like),
                                cb.like(cb.lower(root.get("email")), like)
                        )
                );
            }

            if (c.getRole() != null && !c.getRole().isBlank()) {
                predicates = cb.and(predicates,
                        cb.equal(root.get("role"), Role.valueOf(c.getRole())));
            }

            if (c.getStatus() != null && !c.getStatus().isBlank()) {
                predicates = cb.and(predicates,
                        cb.equal(root.get("status"), UserStatus.valueOf(c.getStatus())));
            }

            // exclude soft-deleted users
            predicates = cb.and(predicates,
                    cb.isFalse(root.get("deleted")));

            return predicates;
        };
    }
}
