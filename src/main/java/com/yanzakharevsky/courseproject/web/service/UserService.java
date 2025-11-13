package com.yanzakharevsky.courseproject.web.service;

import com.yanzakharevsky.courseproject.web.models.User;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

public interface UserService {

    void saveUser(User user);

    UserDetails loadUserByUsername(String username) throws UsernameNotFoundException;

    User findByLogin(@NotEmpty String username);
}
