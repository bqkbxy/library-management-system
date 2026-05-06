package com.example.library.controller;

import com.example.library.common.ApiResponse;
import com.example.library.dto.AuthDtos.*;
import com.example.library.entity.*;
import com.example.library.repository.*;
import jakarta.validation.Valid;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final UserRepository users;
    private final BookRepository books;
    private final BorrowRecordRepository borrows;
    private final PasswordEncoder encoder;

    public AdminController(UserRepository users, BookRepository books, BorrowRecordRepository borrows, PasswordEncoder encoder) {
        this.users = users;
        this.books = books;
        this.borrows = borrows;
        this.encoder = encoder;
    }

    @GetMapping("/stats")
    public ApiResponse<Map<String, Object>> stats() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("readers", users.countByRole(Role.READER));
        m.put("books", books.count());
        m.put("availableBooks", books.sumAvailableCount());
        m.put("borrowing", borrows.countByStatus(BorrowStatus.BORROWED));
        return ApiResponse.ok(m);
    }

    @GetMapping("/readers")
    public ApiResponse<List<User>> readers(@RequestParam(defaultValue = "") String keyword) {
        return ApiResponse.ok(users.searchReaders(keyword));
    }

    @PostMapping("/readers")
    public ApiResponse<User> createReader(@Valid @RequestBody UserCreateRequest req) {
        if (users.existsByUsername(req.username())) {
            throw new RuntimeException("用户名已存在");
        }
        User u = new User();
        u.setUsername(req.username());
        u.setPassword(encoder.encode(req.password()));
        u.setRealName(req.realName());
        u.setPhone(req.phone());
        u.setEmail(req.email());
        u.setRole(Role.READER);
        return ApiResponse.ok("读者已创建", users.save(u));
    }

    @PutMapping("/readers/{id}")
    public ApiResponse<User> updateReader(@PathVariable Long id, @Valid @RequestBody UserUpdateRequest req) {
        User u = users.findById(id).orElseThrow(() -> new RuntimeException("读者不存在"));
        if (u.getRole() != Role.READER) throw new RuntimeException("只能修改读者信息");
        u.setRealName(req.realName());
        u.setPhone(req.phone());
        u.setEmail(req.email());
        return ApiResponse.ok("读者已更新", users.save(u));
    }

    @DeleteMapping("/readers/{id}")
    public ApiResponse<Void> deleteReader(@PathVariable Long id) {
        if (borrows.existsByUserIdAndStatus(id, BorrowStatus.BORROWED)) {
            throw new RuntimeException("该读者存在未归还图书，无法删除");
        }
        users.deleteById(id);
        return ApiResponse.ok("读者已删除", null);
    }

    @GetMapping("/books")
    public ApiResponse<List<Book>> books(@RequestParam(defaultValue = "") String keyword) {
        return ApiResponse.ok(books.search(keyword));
    }

    @PostMapping("/books")
    public ApiResponse<Book> createBook(@Valid @RequestBody BookRequest req) {
        Book b = new Book();
        fillBook(b, req);
        b.setAvailableCount(req.totalCount());
        return ApiResponse.ok("图书已添加", books.save(b));
    }

    @PutMapping("/books/{id}")
    public ApiResponse<Book> updateBook(@PathVariable Long id, @Valid @RequestBody BookRequest req) {
        Book b = books.findById(id).orElseThrow(() -> new RuntimeException("图书不存在"));
        int borrowed = b.getTotalCount() - b.getAvailableCount();
        if (req.totalCount() < borrowed) {
            throw new RuntimeException("总库存不能小于当前借出数量：" + borrowed);
        }
        fillBook(b, req);
        b.setAvailableCount(req.totalCount() - borrowed);
        return ApiResponse.ok("图书已更新", books.save(b));
    }

    @DeleteMapping("/books/{id}")
    public ApiResponse<Void> deleteBook(@PathVariable Long id) {
        if (borrows.existsByBookIdAndStatus(id, BorrowStatus.BORROWED)) {
            throw new RuntimeException("该图书存在未归还记录，无法删除");
        }
        books.deleteById(id);
        return ApiResponse.ok("图书已删除", null);
    }

    @GetMapping("/borrows")
    public ApiResponse<List<BorrowRecord>> borrowRecords() {
        return ApiResponse.ok(borrows.findAllByOrderByCreatedAtDesc());
    }

    @PostMapping("/borrows")
    public ApiResponse<BorrowRecord> createBorrow(@RequestParam Long readerId, @RequestParam Long bookId) {
        User reader = users.findById(readerId).orElseThrow(() -> new RuntimeException("读者不存在"));
        Book book = books.findById(bookId).orElseThrow(() -> new RuntimeException("图书不存在"));
        if (reader.getRole() != Role.READER) throw new RuntimeException("请选择读者账号");
        return ApiResponse.ok("借阅登记成功", borrowFor(reader, book));
    }

    @PutMapping("/borrows/{id}/return")
    public ApiResponse<BorrowRecord> returnBook(@PathVariable Long id) {
        return ApiResponse.ok("归还成功", returnRecord(id));
    }

    private void fillBook(Book b, BookRequest req) {
        b.setIsbn(req.isbn());
        b.setTitle(req.title());
        b.setAuthor(req.author());
        b.setPublisher(req.publisher());
        b.setCategory(req.category());
        b.setTotalCount(req.totalCount());
        b.setCoverUrl(req.coverUrl());
        b.setDescription(req.description());
    }

    private BorrowRecord borrowFor(User user, Book book) {
        if (book.getAvailableCount() <= 0) throw new RuntimeException("图书暂无库存");
        BorrowRecord r = new BorrowRecord();
        r.setUser(user);
        r.setBook(book);
        r.setBorrowDate(LocalDateTime.now());
        r.setDueDate(LocalDateTime.now().plusDays(30));
        r.setStatus(BorrowStatus.BORROWED);
        book.setAvailableCount(book.getAvailableCount() - 1);
        books.save(book);
        return borrows.save(r);
    }

    private BorrowRecord returnRecord(Long id) {
        BorrowRecord r = borrows.findById(id).orElseThrow(() -> new RuntimeException("借阅记录不存在"));
        if (r.getStatus() == BorrowStatus.RETURNED) throw new RuntimeException("该书籍已经归还");
        r.setStatus(BorrowStatus.RETURNED);
        r.setReturnDate(LocalDateTime.now());
        Book book = r.getBook();
        book.setAvailableCount(book.getAvailableCount() + 1);
        books.save(book);
        return borrows.save(r);
    }
}
