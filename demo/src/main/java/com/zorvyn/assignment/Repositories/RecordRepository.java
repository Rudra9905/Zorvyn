package com.zorvyn.assignment.Repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.zorvyn.assignment.entity.Record;


//the interface who handle the database operation(SQL queries) for for the Record entity using jpa repository 
public interface RecordRepository extends JpaRepository<Record, Long>, JpaSpecificationExecutor<Record> {
}