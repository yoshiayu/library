package com.example.library.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.library.entity.Loan;

@Repository
public interface LoanRepository extends JpaRepository<Loan, Long> {
	// ユーザーの返却されていない貸出一覧
	List<Loan> findByUserIdAndReturnDateIsNull(Long userId);

	// 全ユーザーの返却されていない貸出一覧（管理者用）
	List<Loan> findByReturnDateIsNull();
}