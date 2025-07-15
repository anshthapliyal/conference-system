package com.ansh.ConferenceManagementSystem.repository;

import com.ansh.ConferenceManagementSystem.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface UserRepository extends JpaRepository<User, Long> {

    @Query("SELECT DISTINCT u FROM User u JOIN u.authorities r WHERE r.name = 'ROLE_ADMIN'")
    List<User> findAllAdmins();

    User findByUsername(String username);

    @Query("SELECT u FROM User u JOIN FETCH u.authorities r WHERE r.name = 'ROLE_ADMIN' AND u.username = :username")
    User getAdminDetails(@Param("username") String username);

    @Query(value = """
            SELECT u.*, r.name AS role_name
                    FROM users u
                    JOIN users_roles ur ON u.user_id = ur.username_id
                    JOIN authority r ON ur.role_id = r.role_id
                    WHERE r.name = :roleName;
    """, nativeQuery = true)
    List<User> findAllCandidates(@Param("roleName") String roleName);

    @Query("SELECT DISTINCT u FROM User u JOIN u.authorities r WHERE r.name = 'ROLE_CLIENTADMIN'")
    List<User> findAllClientAdmins();

    @Query("SELECT DISTINCT u FROM User u JOIN u.authorities r WHERE u.id = :id AND r.name = 'ROLE_CLIENTADMIN'")
    User findClientById(long id);

}