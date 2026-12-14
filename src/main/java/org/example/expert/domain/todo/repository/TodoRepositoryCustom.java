package org.example.expert.domain.todo.repository;

import org.example.expert.domain.todo.dto.response.TodoSearchResponse;
import org.example.expert.domain.todo.entity.Todo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.Optional;

public interface TodoRepositoryCustom {
	Optional<Todo> findByIdWithUser(Long todoId);

	// 👇 Projection 페이징 검색 메서드 추가
	Page<TodoSearchResponse> searchTodosWithProjection(
		String title,
		String managerNickname,
		LocalDateTime startDate,
		LocalDateTime endDate,
		Pageable pageable
	);
}
