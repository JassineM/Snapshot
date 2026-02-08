package edu.fra.uas.user_management_service.model;

/**
 * Roles Enumeration
 * 
 * Defines the different user roles available in the system.
 * Each role represents a specific type of user with distinct permissions and responsibilities.
 * 
 * Roles:
 * - Student: A user with student privileges, can view grades and course materials
 * - Lecturer: A user with lecturer privileges, can manage courses and grade students
 * - ExaminationOffice: A user with examination office privileges, can manage exams and grades
 * 
 * @author User Management Service
 * @version 1.0
 */
public enum Roles {

    /**
     * Student role - for users enrolled in courses.
     */
    Student,

    /**
     * Lecturer role - for instructors and teaching staff.
     */
    Lecturer,

    /**
     * ExaminationOffice role - for examination and assessment management.
     */
    ExaminationOffice

}
