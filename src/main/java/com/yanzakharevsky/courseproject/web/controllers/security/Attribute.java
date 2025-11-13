package com.yanzakharevsky.courseproject.web.controllers.security;

import com.yanzakharevsky.courseproject.web.repository.UserRepository;
import org.springframework.context.support.BeanDefinitionDsl;
import org.springframework.ui.Model;

import java.util.Arrays;


public class Attribute extends SecurityUtil {

    public Attribute(UserRepository userRepository) {
        super(userRepository);
    }

    protected void getCurrentUser(Model model){
        model.addAttribute("role", getRole());
        model.addAttribute("user", getSessionUser());
    }
    protected void UsersAttribute(Model model){
        getCurrentUser(model);
        model.addAttribute("users", userRepository.findAll());
        model.addAttribute("roles", Arrays.asList(BeanDefinitionDsl.Role.values()));
    }
}
