package edu.fra.uas.user_management_service;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import edu.fra.uas.user_management_service.repository.UserRepository;
import edu.fra.uas.user_management_service.model.Roles;
import edu.fra.uas.user_management_service.model.User;

@SpringBootTest
@Transactional
class UserManagementServiceApplicationTests {

	@Autowired
	private UserRepository userRepository;

	@Test
	void contextLoads() {
	}

	@Test
	void testCreateUser() {
		// ID auf null setzen, damit die DB sie generiert
		User user = new User(null, "John", "Doe", "john.doe@example.com", Roles.Student);
		User savedUser = userRepository.save(user);
		
		assertNotNull(savedUser);
		assertNotNull(savedUser.getId()); // Prüfen, ob ID generiert wurde
		assertEquals("John", savedUser.getFirstname());
	}

	@Test
	void testGetUser() {
		// Erst einen User erstellen, damit wir sicher etwas finden
		User user = new User(null, "Jane", "Doe", "jane.doe@example.com", Roles.Student);
		user = userRepository.save(user);

		// Dann abrufen
		User foundUser = userRepository.findById(user.getId()).orElse(null);
		assertNotNull(foundUser);
		assertEquals("Jane", foundUser.getFirstname());
	}

	@Test
	void testUpdateUser() {
		User user = new User(null, "John", "Doe", "john.doe@example.com", Roles.Student);
		user = userRepository.save(user);

		user.setLastname("Smith");
		User updatedUser = userRepository.save(user);
		assertEquals("Smith", updatedUser.getLastname());
	}

	@Test
	void testDeleteUser() {
		User user = new User(null, "John", "Doe", "john.doe@example.com", Roles.Student);
		user = userRepository.save(user);
		Long id = user.getId();

		userRepository.deleteById(id);
		User deletedUser = userRepository.findById(id).orElse(null);
		assertNull(deletedUser);
	}

	@Test
	void testGetAllUsers() {
		userRepository.save(new User(null, "John", "Doe", "john.doe@example.com", Roles.Student));
		Iterable<User> users = userRepository.findAll();
		assertNotNull(users);
		assertTrue(users.iterator().hasNext());
	}

}
