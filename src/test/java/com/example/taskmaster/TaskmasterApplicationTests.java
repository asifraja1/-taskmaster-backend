package com.example.taskmaster;

import com.example.taskmaster.Entity.UserEntity;
import com.example.taskmaster.dto.Userdto;
import org.junit.jupiter.api.Test;

class TaskmasterApplicationTests {

	@Test
	void basicDtoUsageCompiles() {
		Userdto dto = new Userdto("user", "password", "user@example.com");
		UserEntity entity = new UserEntity();
		entity.setUsername(dto.getUsername());
	}
}
