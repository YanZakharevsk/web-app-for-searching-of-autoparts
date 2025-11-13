package com.yanzakharevsky.courseproject.web.controllers;

import com.yanzakharevsky.courseproject.web.controllers.security.Attribute;
import com.yanzakharevsky.courseproject.web.controllers.validation.ClientValidationGroup;
import com.yanzakharevsky.courseproject.web.controllers.validation.SellerValidationGroup;
import com.yanzakharevsky.courseproject.web.models.User;
import com.yanzakharevsky.courseproject.web.models.enums.Role;
import com.yanzakharevsky.courseproject.web.repository.UserRepository;
import com.yanzakharevsky.courseproject.web.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.liquibase.LiquibaseProperties;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController extends Attribute {

    private UserService userService;

    public AuthController(UserRepository userRepository, UserService userService) {
        super(userRepository);
        this.userService = userService;
    }

    @Autowired
    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder ,UserService userService) {
        super(userRepository);
        this.userRepository = userRepository;
        this.userService = userService;
    }

    @GetMapping("/login")
    public String login(@RequestParam(value="blocked",required = false)String blocked,
                        @RequestParam(value="error",required = false)String error,
                        Model model) {
        getCurrentUser(model);
        if (blocked != null) {
            model.addAttribute("blockMessage", "Аккаунт заблокирован");
        } else if (error != null) {
            model.addAttribute("errorMessage", "Неверный логин или пароль.");
        }
        return "login";
    }

    @GetMapping("/register")
    public String getRegisterForm(Model model) {
        User user = new User();
        model.addAttribute("user", user);
        return "register";
    }

    @PostMapping("/register/save")
    public String registerClient(
            @Validated(ClientValidationGroup.class) @ModelAttribute("user") User user,
            BindingResult bindingResult,
            @RequestParam String confirmPassword,
            Model model) {

        return processRegistration(user, bindingResult, confirmPassword, model, Role.CLIENT);
    }

    @PostMapping("/register/save/seller")
    public String registerSeller(
            @Validated(SellerValidationGroup.class) @ModelAttribute("user") User user,
            BindingResult bindingResult,
            @RequestParam String confirmPassword,
            Model model) {

        return processRegistration(user, bindingResult, confirmPassword, model, Role.SELLER);
    }

    private String processRegistration(User user, BindingResult bindingResult,
                                       String confirmPassword, Model model, Role role) {
        user.setRole(role);
        User existingUser = userService.findByLogin(user.getUsername());
        if (existingUser != null) {
            bindingResult.rejectValue("login", "error.user",
                    "Пользователь с таким логином уже существует");
        }

        if (!user.getPassword().equals(confirmPassword)) {
            model.addAttribute("passwordError", "Пароли не совпадают");
            return "register";
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("isSeller", role == Role.SELLER);
            return "register";
        }


        userService.saveUser(user);
        return "redirect:/login?success";
    }

}
