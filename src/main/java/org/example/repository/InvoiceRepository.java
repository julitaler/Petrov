package org.example.repository;

import org.example.model.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    List<Invoice> findByCustomerIdOrderByIssuedDateDesc(Long customerId);
    List<Invoice> findByProjectIdOrderByIssuedDateDesc(Long projectId);
}
