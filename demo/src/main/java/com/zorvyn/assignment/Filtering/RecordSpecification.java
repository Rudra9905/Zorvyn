package com.zorvyn.assignment.Filtering;

import java.util.List;
import java.time.LocalDate;
import java.util.ArrayList;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import com.zorvyn.assignment.Enums.RecordType;
import com.zorvyn.assignment.entity.Record;

public class RecordSpecification {


    // the filter method who help us to filter the request by type , category , date range.
    public static Specification<Record> filter(
            RecordType type,
            String category,
            LocalDate startDate,
            LocalDate endDate) {
        return (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            if (type != null)
                predicates.add(cb.equal(root.get("type"), type));

            if (category != null)
                predicates.add(cb.equal(root.get("category"), category));

            if (startDate != null)
                predicates.add(cb.greaterThanOrEqualTo(root.get("date"), startDate));

            if (endDate != null)
                predicates.add(cb.lessThanOrEqualTo(root.get("date"), endDate));

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    public static Specification<Record> belongsToUser(Long userId) {
        return (root, query, cb) -> cb.equal(root.get("user").get("id"), userId);
    }
}