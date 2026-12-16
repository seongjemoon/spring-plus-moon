package org.example.expert.domain.log.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Getter
@Entity
@NoArgsConstructor
@Table(name = "log")
@EntityListeners(AuditingEntityListener.class)
public class Log {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "requester_id", nullable = false)
	private Long requesterId;

	@Column(name = "target_user_id")
	private Long targetUserId;

	@Column(name = "status", nullable = false, length = 20)
	private String status;

	@Column(name = "message")
	private String message;

	@CreatedDate
	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	public Log(Long requesterId, Long targetUserId, String status, String message) {
		this.requesterId = requesterId;
		this.targetUserId = targetUserId;
		this.status = status;
		this.message = message;
	}
}
