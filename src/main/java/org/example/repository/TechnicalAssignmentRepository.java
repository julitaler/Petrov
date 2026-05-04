package org.example.repository;

import org.example.model.TechnicalAssignment;
import org.example.model.TzStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TechnicalAssignmentRepository extends JpaRepository<TechnicalAssignment, Long> {
    List<TechnicalAssignment> findByCustomerIdOrderByCreatedDateDesc(Long customerId);
    List<TechnicalAssignment> findByStatusOrderByCreatedDateDesc(TzStatus status);
    List<TechnicalAssignment> findAllByOrderByCreatedDateDesc();
}
