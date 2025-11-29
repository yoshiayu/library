package com.example.library.service;

import com.example.library.entity.Book;
import com.example.library.entity.Loan;
import com.example.library.entity.User;
import com.example.library.repository.BookRepository;
import com.example.library.repository.LoanRepository;
import com.example.library.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class LibraryService {

    private final BookRepository bookRepository;
    private final LoanRepository loanRepository;
    private final UserRepository userRepository;

    public LibraryService(BookRepository bookRepository, LoanRepository loanRepository, UserRepository userRepository) {
        this.bookRepository = bookRepository;
        this.loanRepository = loanRepository;
        this.userRepository = userRepository;
    }

    public List<Book> findAllBooks() {
        return bookRepository.findAll();
    }

    public List<Book> searchBooks(String query) {
        if (query == null || query.isBlank()) {
            return bookRepository.findAll();
        }
        return bookRepository.findByTitleContainingOrAuthorContaining(query, query);
    }

    public Book findBookById(Long id) {
        return bookRepository.findById(id).orElseThrow(() -> new RuntimeException("Book not found"));
    }

    // 貸出処理
    public void loanBook(Long bookId, String username) {
        Book book = findBookById(bookId);
        if (!"AVAILABLE".equals(book.getStatus())) {
            throw new IllegalStateException("Book is not available");
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 書籍ステータス更新
        book.setStatus("LOANED");
        bookRepository.save(book);

        // 貸出記録作成
        Loan loan = new Loan();
        loan.setBook(book);
        loan.setUser(user);
        loan.setLoanDate(LocalDate.now());
        loan.setDueDate(LocalDate.now().plusWeeks(2)); // 2週間貸出
        loanRepository.save(loan);
    }

    // 返却処理 (ID指定)
    public void returnBook(Long loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new RuntimeException("Loan record not found"));
        
        if (loan.getReturnDate() != null) {
            throw new IllegalStateException("Already returned");
        }

        // 書籍ステータス更新
        Book book = loan.getBook();
        book.setStatus("AVAILABLE");
        bookRepository.save(book);

        // 返却日記録
        loan.setReturnDate(LocalDate.now());
        loanRepository.save(loan);
    }

    // ユーザーの現在貸出中リスト
    public List<Loan> findActiveLoansByUser(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return loanRepository.findByUserIdAndReturnDateIsNull(user.getId());
    }

    // 管理者用: 全貸出中リスト
    public List<Loan> findAllActiveLoans() {
        return loanRepository.findByReturnDateIsNull();
    }
}