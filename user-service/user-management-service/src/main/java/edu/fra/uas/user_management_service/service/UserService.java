package edu.fra.uas.user_management_service.service;

import edu.fra.uas.user_management_service.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * UserService
 *
 * Application service that encapsulates user-related business logic.
 * Responsibilities:
 * - Coordinates access to the data layer via {@link UserRepository}
 *
 * Controllers should prefer calling this service rather than interacting
 * with repositories directly, to keep presentation and domain concerns separate.
 */
@Service
public class UserService {

	/**
	 * Injected Spring Data repository providing CRUD operations for User entities.
	 */
	@Autowired
	private UserRepository userRepository;


}
