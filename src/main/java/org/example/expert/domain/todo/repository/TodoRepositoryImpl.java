package org.example.expert.domain.todo.repository;

import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.example.expert.domain.todo.dto.response.TodoSearchResponse;
import org.example.expert.domain.todo.entity.Todo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.example.expert.domain.comment.entity.QComment.comment;
import static org.example.expert.domain.manager.entity.QManager.manager;
import static org.example.expert.domain.todo.entity.QTodo.todo;
import static org.example.expert.domain.user.entity.QUser.user;

@RequiredArgsConstructor
public class TodoRepositoryImpl implements TodoRepositoryCustom {

	private final JPAQueryFactory queryFactory;

	@Override
	public Optional<Todo> findByIdWithUser(Long todoId) {
		Todo result = queryFactory
			.selectFrom(todo)
			.leftJoin(todo.user, user).fetchJoin()
			.where(todo.id.eq(todoId))
			.fetchOne();

		return Optional.ofNullable(result);
	}

	@Override
	public Page<TodoSearchResponse> searchTodosWithProjection(
		String title,
		String managerNickname,
		LocalDateTime startDate,
		LocalDateTime endDate,
		Pageable pageable
	) {
		List<TodoSearchResponse> results = queryFactory
			.select(Projections.constructor(
				TodoSearchResponse.class,
				todo.title,
				manager.id.countDistinct(),
				comment.id.countDistinct()
			))
			.from(todo)
			.leftJoin(todo.managers, manager)
			.leftJoin(todo.comments, comment)
			.where(
				titleContains(title),
				managerNicknameContains(managerNickname),
				createdAtBetween(startDate, endDate)
			)
			.groupBy(todo.id)
			.orderBy(todo.createdAt.desc())
			.offset(pageable.getOffset())
			.limit(pageable.getPageSize())
			.fetch();

		Long total = queryFactory
			.select(todo.countDistinct())
			.from(todo)
			.leftJoin(todo.managers, manager)
			.where(
				titleContains(title),
				managerNicknameContains(managerNickname),
				createdAtBetween(startDate, endDate)
			)
			.fetchOne();

		return new PageImpl<>(results, pageable, total != null ? total : 0L);
	}

	private BooleanExpression titleContains(String title) {
		return StringUtils.hasText(title) ? todo.title.contains(title) : null;
	}

	private BooleanExpression managerNicknameContains(String nickname) {
		return StringUtils.hasText(nickname) ? manager.user.nickname.contains(nickname) : null;
	}

	private BooleanExpression createdAtBetween(LocalDateTime startDate, LocalDateTime endDate) {
		if (startDate != null && endDate != null) {
			return todo.createdAt.between(startDate, endDate);
		} else if (startDate != null) {
			return todo.createdAt.goe(startDate);
		} else if (endDate != null) {
			return todo.createdAt.loe(endDate);
		}
		return null;
	}
}
