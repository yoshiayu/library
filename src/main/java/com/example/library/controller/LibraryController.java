package com.example.library.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.library.service.LibraryService;

@Controller
public class LibraryController {

	private final LibraryService libraryService;

	public LibraryController(LibraryService libraryService) {
		this.libraryService = libraryService;
	}

	// トップページ（書籍検索）
	@GetMapping("/")
	public String index(@RequestParam(required = false) String query, Model model) {
		model.addAttribute("books", libraryService.searchBooks(query));
		model.addAttribute("query", query);
		return "index";
	}

	// ログインページ
	@GetMapping("/login")
	public String login() {
		return "login";
	}

	// 書籍詳細
	@GetMapping("/book/{id}")
	public String bookDetail(@PathVariable Long id, Model model) {
		model.addAttribute("book", libraryService.findBookById(id));
		return "detail";
	}

	// 貸出処理（POST）
	@PostMapping("/book/{id}/loan")
	public String loanBook(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails) {
		libraryService.loanBook(id, userDetails.getUsername());
		return "redirect:/mypage";
	}

	// マイページ（自分の貸出状況）
	@GetMapping("/mypage")
	public String myPage(@AuthenticationPrincipal UserDetails userDetails, Model model) {
		model.addAttribute("loans", libraryService.findActiveLoansByUser(userDetails.getUsername()));
		return "my_page";
	}

	// 管理者: 貸出中一覧と返却処理
	@GetMapping("/admin/loans")
	public String adminLoans(Model model) {
		model.addAttribute("loans", libraryService.findAllActiveLoans());
		return "admin_loans";
	}

	@PostMapping("/admin/loans/{id}/return")
	public String returnBook(@PathVariable Long id) {
		libraryService.returnBook(id);
		return "redirect:/admin/loans";
	}
}