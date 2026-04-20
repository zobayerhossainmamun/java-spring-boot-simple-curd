package com.mamun.curd.repositories;

import com.mamun.curd.models.Like;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface LikeRepository extends JpaRepository<Like, Long> {
    List<Like> findByPostId(Long postId);
    List<Like> findByUserId(Long userId);
    Optional<Like> findByUserIdAndPostId(Long userId, Long postId);
    boolean existsByUserIdAndPostId(Long userId, Long postId);
    void deleteByUserIdAndPostId(Long userId, Long postId);
    long countByPostId(Long postId);
    long countByUserId(Long userId);
    
    @Query("SELECT COUNT(l) FROM Like l WHERE l.postId IN (SELECT p.id FROM Post p WHERE p.user = :username)")
    long countTotalLikesByUsername(@Param("username") String username);
}
