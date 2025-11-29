package com.example.library;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.library.entity.Book;
import com.example.library.entity.User;
import com.example.library.repository.BookRepository;
import com.example.library.repository.UserRepository;

@SpringBootApplication
public class LibraryApplication {

	public static void main(String[] args) {
		SpringApplication.run(LibraryApplication.class, args);
	}

	// 起動時にテストデータを投入（schema.sqlの代わりにJava側で行う例）
	@Bean
	public CommandLineRunner initData(UserRepository userRepo, BookRepository bookRepo,
			PasswordEncoder passwordEncoder) {
		return args -> {
			// ★ いったん全削除（開発環境用）
			//			loanRepo.deleteAll(); // LoanRepository もあるなら先に削除
			userRepo.deleteAll();
			bookRepo.deleteAll();

			// Adminユーザー (pass: admin123)
			User admin = new User("admin", passwordEncoder.encode("admin123"), "図書館 管理者", "ADMIN");
			userRepo.save(admin);

			// 一般ユーザー (pass: user123)
			User user = new User("user", passwordEncoder.encode("user123"), "一般 利用者", "USER");
			userRepo.save(user);

			bookRepo.save(new Book("Java入門", "山田太郎", "978-0000000001", "AVAILABLE"));
			bookRepo.save(new Book("Spring Boot実践", "鈴木一郎", "978-0000000002", "AVAILABLE"));
			bookRepo.save(new Book("PostgreSQL徹底攻略", "佐藤次郎", "978-0000000003", "LOANED"));
		};
	}

}