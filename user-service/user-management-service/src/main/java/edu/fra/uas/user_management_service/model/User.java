package edu.fra.uas.user_management_service.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * User Entity Class
 * 
 * Represents a user in the system with personal information and role assignment.
 * This entity is mapped to a database table using JPA annotations.
 * 
 * Fields:
 * - id: Unique identifier for the user (primary key)
 * - firstname: User's first name
 * - lastname: User's last name
 * - email: User's email address
 * - role: User's role in the system (Student, Lecturer, ExaminationOffice)
 * 
 * @author User Management Service
 * @version 1.0
 */
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String firstname;
    private String lastname;
    private String email;
    private Roles role;

    
    /**
     * Default constructor for JPA
     */
    public User() {
    }

    /**
     * Constructor to create a new User instance.
     * 
     * @param id the unique identifier
     * @param firstname the user's first name
     * @param lastname the user's last name
     * @param email the user's email address
     * @param role the user's role (Student, Lecturer, or ExaminationOffice)
     */
    public User(Long id, String firstname, String lastname, String email, Roles role) {
        this.id = id;
        this.firstname = firstname;
        this.lastname = lastname;
        this.email = email;
        this.role = role;
    }

    public Long getId() {
        return id;
    }

    /**
     * Sets the user's unique identifier.
     * 
     * @param id the ID to set
     */
    public void setId(Long id) {
        this.id = id;
    }

    public String getFirstname() {
        return firstname;
    }

    /**
     * Sets the user's first name.
     * 
     * @param firstname the first name to set
     */
    public void setFirstname(String firstname) {
        this.firstname = firstname;
    }

    public String getLastname() {
        return lastname;
    }

    /**
     * Sets the user's last name.
     * 
     * @param lastname the last name to set
     */
    public void setLastname(String lastname) {
        this.lastname = lastname;
    }

    public String getEmail() {
        return email;
    }

    /**
     * Sets the user's email address.
     * 
     * @param email the email address to set
     */
    public void setEmail(String email) {
        this.email = email;
    }

    public Roles getRole() {
        return role;
    }

    /**
     * Sets the user's role in the system.
     * 
     * @param role the role to set (Student, Lecturer, or ExaminationOffice)
     */
    public void setRole(Roles role) {
        this.role = role;
    }
}


