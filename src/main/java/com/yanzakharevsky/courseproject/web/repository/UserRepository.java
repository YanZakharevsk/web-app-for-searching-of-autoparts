package com.yanzakharevsky.courseproject.web.repository;

import com.yanzakharevsky.courseproject.web.models.User;
import com.yanzakharevsky.courseproject.web.models.enums.Role;
import org.apache.catalina.util.Introspection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface UserRepository extends JpaRepository<User, Integer> {

    User findByLogin(String login);

    User findFirstByLogin(String login);

    List<User> findByRole(Role role);

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.listings WHERE u.login = :login")
    User findByLoginWithListings(@Param("login") String login);

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.notesListing WHERE u.login = :login")
    User findByLoginWithNotes(@Param("login") String login);
}
