package edu.fra.uas.user_management_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import edu.fra.uas.user_management_service.model.User;

/**
 * UserRepository is the data access layer for the user entity
 * 
 * This interface extends JpaRepository and privides methods for 
 * CRUD-Operations (Create, Read, Update, Delete) for user objects.
 * 
 * Spring Data JPA genrates an automatic implementation of this interface during the runtime. 
 * 
 * @param <User> The entity class that is handled by this repository 
 * @param <Long> the file type of the primary key (ID) of the user entity 
 * Do not confuse with controller hasmap where we have all users stored as <Long,User> and
 * each one is accessible by its ID (key).
 */
public interface UserRepository extends JpaRepository<User, Long> {
    
    // Query methods can be added hier 
    // there are automatically available methods like save, findById,...
}






