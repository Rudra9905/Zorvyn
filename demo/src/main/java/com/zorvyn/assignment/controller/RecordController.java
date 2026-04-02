package com.zorvyn.assignment.controller;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;

import com.zorvyn.assignment.Enums.RecordType;
import com.zorvyn.assignment.dto.RecordRequest;
import com.zorvyn.assignment.dto.RecordResponse;
import com.zorvyn.assignment.entity.Record;
import com.zorvyn.assignment.entity.User;
import com.zorvyn.assignment.service.RecordService;

@RestController
@RequestMapping("/records")
public class RecordController {

    @Autowired
    private RecordService service;

    @PostMapping
    public RecordResponse create(@RequestBody RecordRequest req) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User authenticatedUser = (User) auth.getPrincipal();
        Record saved = service.create(req, authenticatedUser);
        return mapToResponse(saved);
    }

    private RecordResponse mapToResponse(Record record) {
        RecordResponse response = new RecordResponse();
        response.setId(record.getId());
        response.setAmount(record.getAmount());
        response.setType(record.getType());
        response.setCategory(record.getCategory());
        response.setDate(record.getDate());
        response.setDescription(record.getDescription());
        response.setUserId(record.getUser() != null ? record.getUser().getId() : null);
        return response;
    }

    @GetMapping
    public Page<RecordResponse> getAll(
            @RequestParam(required = false) RecordType type,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) LocalDate start,
            @RequestParam(required = false) LocalDate end,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User authenticatedUser = (User) auth.getPrincipal();

        Page<Record> records = service.getAll(
                type, category, start, end, null,
                authenticatedUser,
                PageRequest.of(page, size));
        return records.map(this::mapToResponse);
    }

    @GetMapping("/{id}")
    public Page<RecordResponse> getByUserId(
            @PathVariable Long id,
            @RequestParam(required = false) RecordType type,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) LocalDate start,
            @RequestParam(required = false) LocalDate end,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User authenticatedUser = (User) auth.getPrincipal();

        Page<Record> records = service.getAll(
                type, category, start, end, id,
                authenticatedUser,
                PageRequest.of(page, size));
        return records.map(this::mapToResponse);
    }

    @PutMapping("/{id}")
    public RecordResponse update(@PathVariable Long id, @RequestBody RecordRequest req) {
        Record updated = service.update(id, req);
        return mapToResponse(updated);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}