package com.yanzakharevsky.courseproject.web.controllers;

import com.yanzakharevsky.courseproject.web.controllers.security.Attribute;
import com.yanzakharevsky.courseproject.web.models.Listing;
import com.yanzakharevsky.courseproject.web.models.ListingImage;
import com.yanzakharevsky.courseproject.web.models.User;
import com.yanzakharevsky.courseproject.web.models.Vehicle;
import com.yanzakharevsky.courseproject.web.models.dto.ListingRequest;
import com.yanzakharevsky.courseproject.web.models.enums.Category;
import com.yanzakharevsky.courseproject.web.repository.BrandAutoPartRepository;
import com.yanzakharevsky.courseproject.web.repository.UserRepository;
import com.yanzakharevsky.courseproject.web.repository.VehicleRepository;
import com.yanzakharevsky.courseproject.web.service.ListingService;
import com.yanzakharevsky.courseproject.web.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.stream.Collectors;

@Controller
@RequestMapping("/profile")
public class UserProfileController extends Attribute {

    private PasswordEncoder passwordEncoder;
    private UserService userService;
    private final ListingService listingService;
    private final BrandAutoPartRepository brandRepository;
    private final VehicleRepository vehicleRepository;

    @Autowired
    public UserProfileController(UserRepository userRepository, ListingService listingService, BrandAutoPartRepository brandRepository, VehicleRepository vehicleRepository, UserService userService, PasswordEncoder passwordEncoder) {
        super(userRepository);
        this.listingService = listingService;
        this.brandRepository = brandRepository;
        this.vehicleRepository = vehicleRepository;
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public String profile(Model model) {
        User user = userRepository.findByLoginWithListings(getSessionUser().getUsername());
        userRepository.findByLoginWithNotes(getSessionUser().getUsername());
        getCurrentUser(model);
        model.addAttribute("user", user);
        return "profile";
    }

    @PostMapping("/update-name")
    public String updateLogin(@RequestParam String username, Model model) {
        getCurrentUser(model);
        User currentUser = userRepository.findByLogin(getSessionUser().getUsername());
        if (currentUser == null) {
            model.addAttribute("errorMessage", "Пользователь не найден");
            return "profile";
        }
        if (!username.equals(currentUser.getUsername()) && userRepository.findByLogin(username) != null) {
            model.addAttribute("errorMessage", "Имя пользователя уже занято");
            return "profile";
        }
        String loginRegex = "^.{3,}$";
        if (!username.matches(loginRegex)) {
            model.addAttribute("errorMessage", "Логин должен содержать минимум 3 символа");
            return "profile";
        }
        currentUser.setLogin(username);
        model.addAttribute("successMessage", "Имя пользователя успешно изменено");
        userRepository.save(currentUser);
        updateAuthentication(currentUser);
        return "profile";
    }

    @PostMapping("/update-password")
    public String updatePassword(
            @RequestParam String password,
            Model model) {
        getCurrentUser(model);
        User currentUser = userRepository.findByLogin(getSessionUser().getUsername());
        if (currentUser == null) {
            model.addAttribute("errorMessage", "Пользователь не найден");
            return "profile";
        }
        String passwordRegex = "^.{6,}$";
        if (!password.matches(passwordRegex)) {
            model.addAttribute("errorMessage", "Пароль должен содержать минимум 6 символов");
            return "profile";
        }
        String encodedPassword = passwordEncoder.encode(password);
        currentUser.setPassword(encodedPassword);
        currentUser.setPassword(encodedPassword);
        model.addAttribute("successMessage", "Пароль успешно изменен.");
        userRepository.save(currentUser);
        updateAuthentication(currentUser);
        return "profile";
    }

    private void updateAuthentication(User user) {
        UserDetails updatedUserDetails = userService.loadUserByUsername(user.getUsername());
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Authentication updatedAuth = new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                updatedUserDetails,
                authentication.getCredentials(),
                updatedUserDetails.getAuthorities()
        );
        SecurityContextHolder.getContext().setAuthentication(updatedAuth);
    }

    @PostMapping("/update-organization")
    public String updateOrganization(@RequestParam String organizationName, RedirectAttributes redirectAttributes) {
        User currentUser = getSessionUser();
        currentUser.setOrganizationName(organizationName);
        userRepository.save(currentUser);
        redirectAttributes.addFlashAttribute("successMessage", "Организация обновлена");
        return "redirect:/profile";
    }

    @PostMapping("/update-phone")
    public String updatePhone(@RequestParam String phoneNumber, RedirectAttributes redirectAttributes) {
        // Валидация формата телефона
        if (!phoneNumber.matches("\\(\\d{2}\\) \\d{3}-\\d{2}-\\d{2}")) {
            redirectAttributes.addFlashAttribute("errorMessage", "Неверный формат телефона");
            return "redirect:/profile";
        }
        User currentUser = getSessionUser();
        currentUser.setPhoneNumber(phoneNumber);
        userRepository.save(currentUser);
        redirectAttributes.addFlashAttribute("successMessage", "Телефон обновлен");
        return "redirect:/profile";
    }

    @PostMapping("/update-email")
    public String updateEmail(@RequestParam String email, RedirectAttributes redirectAttributes) {
        // Проверка валидности email
        if (!email.matches("^[\\w-.]+@([\\w-]+\\.)+[\\w-]{2,4}$")) {
            redirectAttributes.addFlashAttribute("errorMessage", "Неверный формат email");
            return "redirect:/profile";
        }
        User currentUser = getSessionUser();
        currentUser.setEmail(email);
        userRepository.save(currentUser);
        redirectAttributes.addFlashAttribute("successMessage", "Email обновлен");
        return "redirect:/profile";
    }

    @PostMapping("/notes/remove/{id}")
    public String removeFromNotes(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes
    ) {
        try {
            User user = getSessionUser();
            listingService.removeListingFromUserNotes(id);
            redirectAttributes.addFlashAttribute("noteSuccess", "Удалено из заметок");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("noteError", "Ошибка: " + e.getMessage());
        }
        return "redirect:/profile";
    }

    @GetMapping("/listings/edit/{id}")
    public String showEditForm(
            @PathVariable Long id,
            Model model
    ) {
        Listing listing = listingService.findListingById(id);


        ListingRequest dto = new ListingRequest();
        dto.setPartName(listing.getAutoPart().getName());
        dto.setBrandId(listing.getAutoPart().getBrand().getId());
        dto.setCategory(listing.getAutoPart().getCategory());
        dto.setVehicleIds(listing.getAutoPart().getVehicle()
                .stream()
                .map(Vehicle::getId)
                .collect(Collectors.toList()));
        dto.setPrice(listing.getPrice());
        dto.setDescription(listing.getDescription());
        dto.setLocation(listing.getLocationAutoPart());
        dto.setImageUrls(listing.getListingImages()
                .stream()
                .map(ListingImage::getImageUrl)
                .collect(Collectors.toList()));

        model.addAttribute("brands", brandRepository.findAllByOrderByNameAsc());
        model.addAttribute("vehicles", vehicleRepository.findAllByOrderByMakeAscModelAsc());
        model.addAttribute("categories", Category.values());
        model.addAttribute("listingId", id);
        model.addAttribute("dto", dto);

        return "listing_edit";
    }

    @PostMapping("/listings/edit/{id}")
    public String editListing(
            @PathVariable Long id,
            @Valid @ModelAttribute("dto") ListingRequest dto,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes,
            Model model
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("brands", brandRepository.findAllByOrderByNameAsc());
            model.addAttribute("vehicles", vehicleRepository.findAllByOrderByMakeAscModelAsc());
            model.addAttribute("categories", Category.values());
            model.addAttribute("listingId", id);
            return "listing_edit";
        }

        try {
            listingService.editListing(id, dto);
            redirectAttributes.addFlashAttribute("success", "Объявление обновлено");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка: " + e.getMessage());
        }
        return "redirect:/profile";
    }

    @PostMapping("/listings/delete/{id}")
    public String deleteListing(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes
    ) {
        try {
            User user = getSessionUser();
            listingService.deleteListing(id);
            redirectAttributes.addFlashAttribute("success", "Объявление удалено");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка: " + e.getMessage());
        }
        return "redirect:/profile";
    }

}
