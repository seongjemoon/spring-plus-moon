package org.example.expert.user;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@SpringBootTest
class UserBulkInsertTest {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Test
	void 유저_100만건_Bulk_Insert() {
		int totalCount = 1_000_000;
		int batchSize = 10_000;
		String sql = "INSERT INTO users (email, password, nickname, user_role, created_at, modified_at) VALUES (?, ?, ?, ?, ?, ?)";

		Timestamp now = Timestamp.valueOf(LocalDateTime.now());
		List<Object[]> batchArgs = new ArrayList<>(batchSize);

		long startTime = System.currentTimeMillis();

		for (int i = 1; i <= totalCount; i++) {
			String randomPrefix = UUID.randomUUID().toString().substring(0, 8);
			String email = "user_" + i + "@test.com";
			String nickname = "nick_" + randomPrefix + "_" + i;

			batchArgs.add(new Object[]{
				email,
				"encoded_password",
				nickname,
				"USER",
				now,
				now
			});

			if (i % batchSize == 0) {
				jdbcTemplate.batchUpdate(sql, batchArgs);
				batchArgs.clear();
			}
		}

		long endTime = System.currentTimeMillis();
		System.out.println("100만 건 삽입 소요 시간: " + (endTime - startTime) + "ms");
	}
}
