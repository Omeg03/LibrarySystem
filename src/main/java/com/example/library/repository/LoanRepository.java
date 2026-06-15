package com.example.library.repository;

import com.example.library.entity.Loan;
import com.example.library.entity.Visitor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LoanRepository extends JpaRepository<Loan, Long>{
    List<Loan> findByReturnedFalse();
}
