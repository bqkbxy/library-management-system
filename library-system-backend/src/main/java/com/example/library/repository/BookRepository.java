package com.example.library.repository;

import com.example.library.entity.Book;
import com.example.library.entity.BorrowStatus;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {
    @Query("select b from Book b where :keyword = '' or b.title like concat('%', :keyword, '%') " +
            "or b.author like concat('%', :keyword, '%') or b.category like concat('%', :keyword, '%') " +
            "or b.isbn like concat('%', :keyword, '%') order by b.id desc")
    List<Book> search(@Param("keyword") String keyword);

    @Query("select b from Book b where b.availableCount > 0 and (:keyword = '' or b.title like concat('%', :keyword, '%') " +
            "or b.author like concat('%', :keyword, '%') or b.category like concat('%', :keyword, '%') " +
            "or b.isbn like concat('%', :keyword, '%')) order by b.id desc")
    List<Book> searchAvailable(@Param("keyword") String keyword);

    @Query("select b from Book b where b.availableCount > 0 and (:keyword = '' or b.title like concat('%', :keyword, '%') " +
            "or b.author like concat('%', :keyword, '%') or b.category like concat('%', :keyword, '%') " +
            "or b.isbn like concat('%', :keyword, '%')) " +
            "and not exists (select r.id from BorrowRecord r where r.book = b and r.user.id = :userId and r.status = :status) " +
            "order by b.id desc")
    List<Book> searchAvailableForReader(@Param("keyword") String keyword,
                                        @Param("userId") Long userId,
                                        @Param("status") BorrowStatus status);

    @Query("select coalesce(sum(b.availableCount), 0) from Book b")
    Long sumAvailableCount();
}
