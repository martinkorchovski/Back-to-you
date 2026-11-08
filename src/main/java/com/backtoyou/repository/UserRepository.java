package com.backtoyou.repository;

import com.backtoyou.model.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {
    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    @Query("select u.role, count(u) from User u group by u.role")
    List<Object[]> countByRole();

    boolean existsByProfilePictureFile(String fileName);
}