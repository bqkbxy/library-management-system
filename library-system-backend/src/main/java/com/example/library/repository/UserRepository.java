package com.example.library.repository;

import com.example.library.entity.Role;
import com.example.library.entity.User;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    boolean existsByUsername(String username);
    long countByRole(Role role);

    @Query("select u from User u where u.role = com.example.library.entity.Role.READER and " +
            "(:keyword = '' or u.username like concat('%', :keyword, '%') or u.realName like concat('%', :keyword, '%') " +
            "or u.phone like concat('%', :keyword, '%') or u.email like concat('%', :keyword, '%')) order by u.id desc")
    List<User> searchReaders(@Param("keyword") String keyword);
}
