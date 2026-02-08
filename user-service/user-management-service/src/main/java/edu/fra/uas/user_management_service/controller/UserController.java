package edu.fra.uas.user_management_service.controller;

import java.util.HashMap;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import edu.fra.uas.user_management_service.model.Roles;
import edu.fra.uas.user_management_service.model.User;
import edu.fra.uas.user_management_service.repository.UserRepository;

@RestController
@RequestMapping("/api/users")  // Base path for user-related endpoints
public class UserController {

    // Logging initialization based on exercise 1
    private static final Logger log = LoggerFactory.getLogger(UserController.class);

    // Holds a map of all users keyed by their ID
    private HashMap<Long, User> usersMap = new HashMap<>();

    @Autowired
    private UserRepository userRepository; // Repository for user data access

    // GET: Retrieve all users
    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> users = userRepository.findAll();
        return new ResponseEntity<>(users, HttpStatus.OK);
    }

    // GET: Retrieve user by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getUserById(@PathVariable("id") Long id) {
        log.debug("Searching for user with ID: {}", id); // Debug log according to exercise 1

        return userRepository.findById(id)
            .map(user -> new ResponseEntity<>(user, HttpStatus.OK))
            // Triggers the GlobalExceptionHandler on errors (Issue #47)
            .orElseThrow(() -> new RuntimeException("User with ID " + id + " not found"));
    }

    // GET: Retrieve user by email
    @GetMapping("/email/{email}")
    public ResponseEntity<User> getUserByEmail(@PathVariable("email") String email) {
        return null;
    }

    // GET: Retrieve users by role
    @GetMapping("/role/{role}")
    public ResponseEntity<List<User>> getUsersByRole(@PathVariable("role") Roles role) {
        // Allows the gateway to perform targeted role-based queries [17, 18]
        return null;
    }

    // GET: Placeholder for user grades overview (IPC to Grade-Service)
    @GetMapping("/{id}/grades")
    public ResponseEntity<?> getUserGrades(@PathVariable("id") Long id) {
        return null;
    }

    // GET: Placeholder for user's chosen examination regulation (IPC to Tenant-Service)
    @GetMapping("/{id}/program")
    public ResponseEntity<?> getUserProgram(@PathVariable("id") Long id) {
        return null;
    }

    // POST: Create a new user
    @PostMapping
    public ResponseEntity<?> createUser(@RequestBody User user) {
        log.info("Request to create a new user: {}", user.getEmail());
        log.debug("[DEBUG] User details - First Name: {}, Last Name: {}, Email: {}", 
                  user.getFirstname(), user.getLastname(), user.getEmail());
        
        User savedUser = userRepository.save(user);
        
        log.info("[SUCCESS] User successfully created with ID: {}", savedUser.getId());
        log.debug("[DEBUG] Saved user: ID={}, Email={}, FirstName={}, LastName={}", 
                  savedUser.getId(), savedUser.getEmail(), 
                  savedUser.getFirstname(), savedUser.getLastname());
        
        // Return according to RESTful standard from exercise 4 [6, 8]
        return new ResponseEntity<>(savedUser, HttpStatus.CREATED);
    }

    // PUT: Update an existing user
    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(@PathVariable("id") Long id, @RequestBody User user) {
        // Preparation for IPC updates [11, 12]
        return null;
    }

    // DELETE: Delete a user
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable("id") Long id) {
        // Prepare standard status code 204 No Content [12, 13]
        return ResponseEntity.noContent().build();
    }

    // Helper: Populates the usersMap with all users from the repository
    public void GetUsers() {
        List<User> users = userRepository.findAll();
        usersMap.clear();
        for (User user : users) {
            usersMap.put(user.getId(), user);
        }
    }

    // Helper: Save a user and refresh the users map
    public void PostUser(User user) {
        userRepository.save(user);
        GetUsers();
    }
    
    // Helper: Retrieve a user by ID from the map
    public void GetUserById(Long id) {
        User user = userRepository.findById(id).orElse(null);
        if (user != null) {
            usersMap.get(id);
        }
    }

}
