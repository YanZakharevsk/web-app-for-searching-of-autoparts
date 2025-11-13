package com.yanzakharevsky.courseproject.web.controllers.security;

import com.yanzakharevsky.courseproject.web.models.User;
import com.yanzakharevsky.courseproject.web.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.ui.Model;
public class SecurityUtil {

    protected UserRepository userRepository;

    @Autowired
    public SecurityUtil(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    protected User getSessionUser(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(authentication != null&&authentication.getPrincipal()instanceof UserDetails userDetails){
            return userRepository.findFirstByLogin(userDetails.getUsername());
        }
        return null;
    }
    protected String getRole(){
        User user = getSessionUser();
        if(user==null) return "NONE";
        return user.getRole() != null ? user.getRole().name() : "NONE";
    }
}
