package com.example.library.controller;

import com.example.library.common.ApiResponse;
import com.example.library.entity.*;
import com.example.library.repository.*;
import com.example.library.security.SecurityUtil;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/reader")
public class ReaderController {
    private final UserRepository users;
    private final BookRepository books;
    private final BorrowRecordRepository borrows;

    public ReaderController(UserRepository users, BookRepository books, BorrowRecordRepository borrows) {
        this.users = users;
        this.books = books;
        this.borrows = borrows;
    }

    @GetMapping("/books")
    public ApiResponse<List<Book>> availableBooks(@RequestParam(defaultValue = "") String keyword) {
        User user = SecurityUtil.currentUser(users);
        return ApiResponse.ok(books.searchAvailableForReader(keyword, user.getId(), BorrowStatus.BORROWED));
    }

    @GetMapping("/borrowed")
    public ApiResponse<List<BorrowRecord>> myBorrowed() {
        User user = SecurityUtil.currentUser(users);
        return ApiResponse.ok(borrows.findByUserIdOrderByCreatedAtDesc(user.getId()));
    }

    @PostMapping("/borrow/{bookId}")
    public ApiResponse<BorrowRecord> borrow(@PathVariable Long bookId) {
        User user = SecurityUtil.currentUser(users);
        Book book = books.findById(bookId).orElseThrow(() -> new RuntimeException("图书不存在"));
        if (book.getAvailableCount() <= 0) throw new RuntimeException("该图书暂无库存");
        if (borrows.existsByUserIdAndBookIdAndStatus(user.getId(), bookId, BorrowStatus.BORROWED)) {
            throw new RuntimeException("你已借阅该书，请归还后再借");
        }
        BorrowRecord r = new BorrowRecord();
        r.setUser(user);
        r.setBook(book);
        r.setBorrowDate(LocalDateTime.now());
        r.setDueDate(LocalDateTime.now().plusDays(30));
        r.setStatus(BorrowStatus.BORROWED);
        book.setAvailableCount(book.getAvailableCount() - 1);
        books.save(book);
        return ApiResponse.ok("借阅成功", borrows.save(r));
    }

    @PutMapping("/return/{recordId}")
    public ApiResponse<BorrowRecord> returnBook(@PathVariable Long recordId) {
        User user = SecurityUtil.currentUser(users);
        BorrowRecord r = borrows.findById(recordId).orElseThrow(() -> new RuntimeException("借阅记录不存在"));
        if (!r.getUser().getId().equals(user.getId())) throw new RuntimeException("只能归还自己的借阅记录");
        if (r.getStatus() == BorrowStatus.RETURNED) throw new RuntimeException("该书籍已经归还");
        r.setStatus(BorrowStatus.RETURNED);
        r.setReturnDate(LocalDateTime.now());
        Book book = r.getBook();
        book.setAvailableCount(book.getAvailableCount() + 1);
        books.save(book);
        return ApiResponse.ok("归还成功", borrows.save(r));
    }
}
