package com.example.todo.repository;

import com.example.todo.entity.Todo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TodoRepository extends JpaRepository<Todo, Long> {
    
    List<Todo> findByCompletedOrderByCreatedAtDesc(Boolean completed);
    
    List<Todo> findByPriorityOrderByCreatedAtDesc(Todo.Priority priority);
    
    @Query("SELECT t FROM Todo t WHERE t.title LIKE %:keyword% OR t.description LIKE %:keyword% ORDER BY t.createdAt DESC")
    List<Todo> findByTitleContainingOrDescriptionContaining(@Param("keyword") String keyword);
    
    List<Todo> findAllByOrderByCreatedAtDesc();
    
    // 기본 카운트 메소드들
    long countByCompleted(Boolean completed);
    
    long countByPriority(Todo.Priority priority);
    
    long countByPriorityAndCompleted(Todo.Priority priority, Boolean completed);
    
    // 날짜 기반 조회
    List<Todo> findByCreatedAtAfter(LocalDateTime date);
    
    List<Todo> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
    
    List<Todo> findByCreatedAtAfterOrUpdatedAtAfter(LocalDateTime createdAfter, LocalDateTime updatedAfter);
}
