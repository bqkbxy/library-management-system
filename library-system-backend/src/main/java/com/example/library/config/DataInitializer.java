package com.example.library.config;

import com.example.library.entity.*;
import com.example.library.repository.*;
import org.springframework.boot.CommandLineRunner;
// Deleted:import org.springframework.context.annotation.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.List;
@Configuration
public class DataInitializer {
    @Bean
    public CommandLineRunner initData(UserRepository users,
                                      BookRepository books,
                                      BorrowRecordRepository borrows,
                                      PasswordEncoder encoder) {
        return args -> {
            ensureUser(users, encoder, "admin", "系统管理员", "13800000000", "admin@shuka.com", Role.ADMIN);
            ensureUser(users, encoder, "reader", "测试读者", "13900000000", "reader@shuka.com", Role.READER);
            ensureUser(users, encoder, "alice", "林晓雨", "13910000001", "alice@shuka.com", Role.READER);
            ensureUser(users, encoder, "bob", "周明轩", "13910000002", "bob@shuka.com", Role.READER);
            ensureUser(users, encoder, "cindy", "陈安琪", "13910000003", "cindy@shuka.com", Role.READER);
            ensureUser(users, encoder, "david", "李文博", "13910000004", "david@shuka.com", Role.READER);
            ensureUser(users, encoder, "emma", "赵小满", "13910000005", "emma@shuka.com", Role.READER);
            ensureUser(users, encoder, "frank", "王子昂", "13910000006", "frank@shuka.com", Role.READER);

            if (books.count() == 0) {
                addDefaultBooks(books);
            } else if (books.count() < 12) {
                addExtraBooks(books);
            }

            if (borrows.count() == 0 && books.count() >= 8) {
                List<Book> bookList = books.findAll();
                User reader = users.findByUsername("reader").orElseThrow();
                User alice = users.findByUsername("alice").orElseThrow();
                User bob = users.findByUsername("bob").orElseThrow();
                User cindy = users.findByUsername("cindy").orElseThrow();
                createBorrowRecord(books, borrows, reader, bookList.get(0), BorrowStatus.BORROWED, 2);
                createBorrowRecord(books, borrows, alice, bookList.get(1), BorrowStatus.BORROWED, 5);
                createBorrowRecord(books, borrows, bob, bookList.get(2), BorrowStatus.RETURNED, 18);
                createBorrowRecord(books, borrows, cindy, bookList.get(3), BorrowStatus.BORROWED, 1);
            }
        };
    }

    private void ensureUser(UserRepository users, PasswordEncoder encoder, String username,
                            String realName, String phone, String email, Role role) {
        if (!users.existsByUsername(username)) {
            User u = new User();
            u.setUsername(username);
            u.setPassword(encoder.encode("123456"));
            u.setRealName(realName);
            u.setPhone(phone);
            u.setEmail(email);
            u.setRole(role);
            users.save(u);
        }
    }

    private void addDefaultBooks(BookRepository books) {
        books.save(new Book("9787115546081", "Java 核心技术", "Cay S. Horstmann", "机械工业出版社", "编程开发", 8, 8, "https://images.unsplash.com/photo-1515879218367-8466d910aaa4?auto=format&fit=crop&w=900&q=80", "Java 基础、面向对象、集合、多线程与工程实践。"));
        books.save(new Book("9787115428028", "深入理解计算机系统", "Randal E. Bryant", "机械工业出版社", "计算机基础", 5, 5, "https://images.unsplash.com/photo-1516321318423-f06f85e504b3?auto=format&fit=crop&w=900&q=80", "从程序员视角理解计算机系统结构与运行机制。"));
        books.save(new Book("9787302517596", "数据库系统概论", "王珊 / 萨师煊", "高等教育出版社", "数据库", 10, 10, "https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?auto=format&fit=crop&w=900&q=80", "数据库原理、关系模型、SQL 与数据库设计。"));
        books.save(new Book("9787111213826", "代码整洁之道", "Robert C. Martin", "人民邮电出版社", "软件工程", 6, 6, "https://images.unsplash.com/photo-1524995997946-a1c2e315a42f?auto=format&fit=crop&w=900&q=80", "提升代码质量与工程可维护性的经典实践。"));
        addExtraBooks(books);
    }

    private void addExtraBooks(BookRepository books) {
        books.save(new Book("9787111558422", "算法图解", "Aditya Bhargava", "人民邮电出版社", "算法", 7, 7, "https://images.unsplash.com/photo-1519389950473-47ba0277781c?auto=format&fit=crop&w=900&q=80", "用图示和示例讲清常用算法与数据结构。"));
        books.save(new Book("9787115293800", "设计模式之美", "GoF / 程序设计", "电子工业出版社", "软件工程", 4, 4, "https://images.unsplash.com/photo-1516979187457-637abb4f9353?auto=format&fit=crop&w=900&q=80", "面向对象设计原则、常见模式和工程应用。"));
        books.save(new Book("9787115479679", "Vue.js 设计与实现", "霍春阳", "人民邮电出版社", "前端开发", 9, 9, "https://images.unsplash.com/photo-1555066931-4365d14bab8c?auto=format&fit=crop&w=900&q=80", "深入理解 Vue 响应式系统、编译器和运行时。"));
        books.save(new Book("9787111641247", "Spring Boot 实战", "Craig Walls", "人民邮电出版社", "后端开发", 8, 8, "https://images.unsplash.com/photo-1555949963-aa79dcee981c?auto=format&fit=crop&w=900&q=80", "Spring Boot Web、数据访问、安全与部署实践。"));
        books.save(new Book("9787111128069", "重构：改善既有代码的设计", "Martin Fowler", "人民邮电出版社", "软件工程", 5, 5, "https://images.unsplash.com/photo-1498050108023-c5249f4df085?auto=format&fit=crop&w=900&q=80", "识别坏味道，通过小步重构提升代码质量。"));
        books.save(new Book("9787111612728", "人月神话", "Frederick P. Brooks", "清华大学出版社", "项目管理", 6, 6, "https://images.unsplash.com/photo-1456513080510-7bf3a84b82f8?auto=format&fit=crop&w=900&q=80", "软件项目管理经典读物。"));
        books.save(new Book("9787115457615", "计算机网络：自顶向下方法", "James F. Kurose", "机械工业出版社", "计算机网络", 7, 7, "https://images.unsplash.com/photo-1544197150-b99a580bb7a8?auto=format&fit=crop&w=900&q=80", "从应用层到链路层理解网络协议。"));
        books.save(new Book("9787115249999", "Effective Java", "Joshua Bloch", "机械工业出版社", "编程开发", 5, 5, "https://images.unsplash.com/photo-1461749280684-dccba630e2f6?auto=format&fit=crop&w=900&q=80", "Java 编程实践与 API 设计建议。"));
        books.save(new Book("9787302423287", "数据结构", "严蔚敏", "清华大学出版社", "算法", 12, 12, "https://images.unsplash.com/photo-1515378791036-0648a3ef77b2?auto=format&fit=crop&w=900&q=80", "线性表、树、图、查找与排序。"));
        books.save(new Book("9787115390592", "MySQL 必知必会", "Ben Forta", "人民邮电出版社", "数据库", 10, 10, "https://images.unsplash.com/photo-1558494949-ef010cbdcc31?auto=format&fit=crop&w=900&q=80", "SQL 查询、表设计、索引和常用数据库操作。"));
        books.save(new Book("9787115541512", "Linux 命令行大全", "William Shotts", "人民邮电出版社", "操作系统", 6, 6, "https://images.unsplash.com/photo-1629654297299-c8506221ca97?auto=format&fit=crop&w=900&q=80", "Shell、文件系统、进程和脚本编写。"));
        books.save(new Book("9787115561237", "前端工程化实践", "书咖技术组", "书咖出版社", "前端开发", 8, 8, "https://images.unsplash.com/photo-1499750310107-5fef28a66643?auto=format&fit=crop&w=900&q=80", "Vite、组件化、构建优化与前端项目规范。"));
        books.save(new Book("9787115577771", "咖啡与阅读", "林木森", "书咖出版社", "人文阅读", 15, 15, "https://images.unsplash.com/photo-1497633762265-9d179a990aa6?auto=format&fit=crop&w=900&q=80", "关于咖啡馆、阅读习惯与城市生活的温暖随笔。"));
        books.save(new Book("9787115588883", "产品经理方法论", "苏远航", "电子工业出版社", "产品设计", 7, 7, "https://images.unsplash.com/photo-1500530855697-b586d89ba3ee?auto=format&fit=crop&w=900&q=80", "需求分析、原型设计、版本规划与用户反馈。"));
        books.save(new Book("9787115599995", "UI 设计从入门到精通", "许知夏", "人民邮电出版社", "设计", 9, 9, "https://images.unsplash.com/photo-1518005020951-eccb494ad742?auto=format&fit=crop&w=900&q=80", "色彩、版式、组件设计与后台系统视觉规范。"));
        books.save(new Book("9787115600002", "Python 数据分析", "Wes McKinney", "机械工业出版社", "数据分析", 6, 6, "https://images.unsplash.com/photo-1526379095098-d400fd0bf935?auto=format&fit=crop&w=900&q=80", "NumPy、Pandas、数据清洗与可视化分析。"));
    }

    private void createBorrowRecord(BookRepository books, BorrowRecordRepository borrows,
                                    User user, Book book, BorrowStatus status, int daysAgo) {
        BorrowRecord record = new BorrowRecord();
        record.setUser(user);
        record.setBook(book);
        LocalDateTime borrowDate = LocalDateTime.now().minusDays(daysAgo);
        record.setBorrowDate(borrowDate);
        record.setDueDate(borrowDate.plusDays(30));
        record.setStatus(status);
        if (status == BorrowStatus.BORROWED) {
            book.setAvailableCount(Math.max(0, book.getAvailableCount() - 1));
            books.save(book);
        } else {
            record.setReturnDate(borrowDate.plusDays(7));
        }
        borrows.save(record);
    }
}
