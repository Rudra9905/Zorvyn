package com.zorvyn.assignment.service;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Comparator;
import java.util.stream.Collectors;

import com.zorvyn.assignment.Enums.RecordType;
import com.zorvyn.assignment.Enums.Role;
import com.zorvyn.assignment.Filtering.RecordSpecification;
import com.zorvyn.assignment.Repositories.RecordRepository;
import com.zorvyn.assignment.entity.Record;
import com.zorvyn.assignment.entity.User;

@Service
public class DashboardService {

        @Autowired
        private RecordRepository repo;

        public Map<String, Object> summary(User authenticatedUser) {

                List<Record> records = getScopedRecords(authenticatedUser);

                double income = records.stream()
                                .filter(r -> r.getType() == RecordType.INCOME)
                                .mapToDouble(Record::getAmount).sum();

                double expense = records.stream()
                                .filter(r -> r.getType() == RecordType.EXPENSE)
                                .mapToDouble(Record::getAmount).sum();

                return Map.of(
                                "income", income,
                                "expense", expense,
                                "balance", income - expense);
        }

        public Map<String, Object> analytics(User authenticatedUser) {

                List<Record> records = getScopedRecords(authenticatedUser);

                Map<String, Double> byCategory = records.stream()
                                .collect(Collectors.groupingBy(
                                                Record::getCategory,
                                                Collectors.summingDouble(Record::getAmount)));

                Map<RecordType, Long> byTypeCount = records.stream()
                                .collect(Collectors.groupingBy(Record::getType, Collectors.counting()));

                return Map.of(
                                "totalRecords", records.size(),
                                "byCategory", byCategory,
                                "byTypeCount", byTypeCount);
        }

        public Map<String, Double> trends(User authenticatedUser) {

                List<Record> records = getScopedRecords(authenticatedUser);
                DateTimeFormatter monthFormatter = DateTimeFormatter.ofPattern("MMM");

                return records.stream()
                                .collect(Collectors.groupingBy(
                                                r -> YearMonth.from(r.getDate()),
                                                Collectors.summingDouble(r -> r.getType() == RecordType.INCOME
                                                                ? r.getAmount()
                                                                : -r.getAmount())))
                                .entrySet()
                                .stream()
                                .sorted(Map.Entry.comparingByKey(Comparator.naturalOrder()))
                                .collect(Collectors.toMap(
                                                entry -> entry.getKey().format(monthFormatter),
                                                Map.Entry::getValue,
                                                (first, second) -> second,
                                                LinkedHashMap::new));
        }

        public Map<String, Double> categoryWise(User authenticatedUser) {

                List<Record> records = getScopedRecords(authenticatedUser);

                return records.stream()
                                .filter(record -> record.getType() == RecordType.EXPENSE)
                                .collect(Collectors.groupingBy(
                                                Record::getCategory,
                                                Collectors.summingDouble(Record::getAmount)));
        }

        private List<Record> getScopedRecords(User authenticatedUser) {
                if (authenticatedUser.getRole() == Role.ADMIN || authenticatedUser.getRole() == Role.ANALYST) {
                        return repo.findAll();
                }

                return repo.findAll(RecordSpecification.belongsToUser(authenticatedUser.getId()));
        }
}