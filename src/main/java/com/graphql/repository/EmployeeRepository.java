package com.graphql.repository;

import com.graphql.entity.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    // Optimized query with join fetch to avoid N+1 problem
    @Query("SELECT e FROM Employee e LEFT JOIN FETCH e.address")
    List<Employee> findAllWithAddress();
    
    @Query("SELECT e FROM Employee e LEFT JOIN FETCH e.address WHERE e.id = :id")
    Optional<Employee> findByIdWithAddress(@Param("id") Long id);

    @Query("SELECT e FROM Employee e LEFT JOIN FETCH e.address WHERE e.role = :role")
    List<Employee> findByRoleWithAddress(@Param("role") String role);
    
    // Original methods for cases where address is not needed
    List<Employee> findByRole(String role);
    
    @Query("SELECT e FROM Employee e WHERE " +
           "LOWER(e.firstName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(e.lastName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(CONCAT(e.firstName, ' ', e.lastName)) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Employee> findByNameContaining(@Param("searchTerm") String searchTerm);
    
    @Query("SELECT CASE WHEN COUNT(e) > 0 THEN true ELSE false END FROM Employee e WHERE e.email = :email")
    boolean existsByEmail(@Param("email") String email);
    
    @Query("SELECT CASE WHEN COUNT(e) > 0 THEN true ELSE false END FROM Employee e WHERE e.email = :email AND e.id != :id")
    boolean existsByEmailAndIdNot(@Param("email") String email, @Param("id") Long id);
    
    // Paginated queries for better performance with large datasets
    Page<Employee> findByRoleOrderByLastName(String role, Pageable pageable);
    
    @Query("SELECT COUNT(e) FROM Employee e WHERE e.role = :role")
    long countByRole(@Param("role") String role);
    
    // Statistics queries
    @Query("SELECT e.role, COUNT(e) FROM Employee e GROUP BY e.role")
    List<Object[]> countEmployeesByRole();
}
