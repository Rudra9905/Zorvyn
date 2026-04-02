package com.zorvyn.assignment.service;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.zorvyn.assignment.Enums.RecordType;
import com.zorvyn.assignment.Enums.Role;
import com.zorvyn.assignment.Filtering.RecordSpecification;
import com.zorvyn.assignment.Repositories.RecordRepository;
import com.zorvyn.assignment.Repositories.UserRepository;
import com.zorvyn.assignment.dto.RecordRequest;
import com.zorvyn.assignment.entity.Record;
import com.zorvyn.assignment.entity.User;

@Service
public class RecordService {

    @Autowired
    private RecordRepository repo;

    @Autowired
    private UserRepository userRepository;

    public Record create(RecordRequest req, User authenticatedUser) {

        // If userId is provided in request, validate and use that user; else use
        // authenticated user
        User owner = authenticatedUser;

        if (req.getUserId() != null) {
            owner = userRepository.findById(req.getUserId())
                    .orElseThrow(() -> new RuntimeException("User with ID " + req.getUserId() + " not found"));
        }

        Record record = new Record();
        record.setAmount(req.getAmount());
        record.setType(req.getType());
        record.setCategory(req.getCategory());
        record.setDate(req.getDate());
        record.setDescription(req.getDescription());
        record.setUser(owner);

        return repo.save(record);
    }

    //paginated and filterable method to get records based on type, category, date range, and user scope.
    public Page<Record> getAll(
            RecordType type,
            String category,
            LocalDate start,
            LocalDate end,
            Long userId,
            User authenticatedUser,
            Pageable pageable) {
        Specification<Record> spec = RecordSpecification.filter(type, category, start, end);

        if (userId != null) {
            if (authenticatedUser.getRole() == Role.VIEWER && !authenticatedUser.getId().equals(userId)) {
                throw new RuntimeException("Viewer can only access their own records");
            }

            spec = spec.and(RecordSpecification.belongsToUser(userId));
        } else if (authenticatedUser.getRole() == Role.VIEWER) {
            spec = spec.and(RecordSpecification.belongsToUser(authenticatedUser.getId()));
        }

        return repo.findAll(spec, pageable);
    }

    public Record update(Long id, RecordRequest req) {
        Record record = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Record with ID " + id + " not found"));

        User owner = record.getUser();
        if (req.getUserId() != null) {
            owner = userRepository.findById(req.getUserId())
                    .orElseThrow(() -> new RuntimeException("User with ID " + req.getUserId() + " not found"));
        }

        record.setAmount(req.getAmount());
        record.setType(req.getType());
        record.setCategory(req.getCategory());
        record.setDate(req.getDate());
        record.setDescription(req.getDescription());
        record.setUser(owner);

        return repo.save(record);
    }

    public void delete(Long id) {
        if (!repo.existsById(id)) {
            throw new RuntimeException("Record with ID " + id + " not found");
        }
        repo.deleteById(id);
    }
}