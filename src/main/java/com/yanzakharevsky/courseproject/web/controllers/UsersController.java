package com.yanzakharevsky.courseproject.web.controllers;

import com.yanzakharevsky.courseproject.web.models.User;
import com.yanzakharevsky.courseproject.web.models.enums.Role;
import com.yanzakharevsky.courseproject.web.repository.UserRepository;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@Data
@RequestMapping("/users")
public class UsersController {

    private final UserRepository userRepository;

    @Autowired
    public UsersController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping
    public String showUsers(Model model){
        List<User> users = userRepository.findAll();
        model.addAttribute("users", users);
        return "users";
    }

    @PostMapping("/edit/{id}")
    public String editUser(@PathVariable("id") int id, @RequestParam("role") Role role){
        User user = userRepository.findById(id).orElseThrow( ()-> new IllegalArgumentException("Невозможно найти пользователя с id:"+id));
        user.setRole(role);
        userRepository.save(user);
        return "redirect:/users";
    }

    @PostMapping("/block/{id}")
    public String toggleUserStatus(@PathVariable("id") int id){
        User user = userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException());
        user.setEnabled(!user.isEnabled());
        userRepository.save(user);
        return "redirect:/users";
    }

    @GetMapping("/delete/{id}")
    public String deleteUser(@PathVariable("id") int id){
        User user = userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException());
        userRepository.delete(user);
        return "redirect:/users";
    }


}
