package com.yanzakharevsky.courseproject.web.controllers;

import com.yanzakharevsky.courseproject.web.controllers.security.Attribute;
import com.yanzakharevsky.courseproject.web.models.BrandAutoPart;
import com.yanzakharevsky.courseproject.web.models.Listing;
import com.yanzakharevsky.courseproject.web.models.ListingImage;
import com.yanzakharevsky.courseproject.web.models.Vehicle;
import com.yanzakharevsky.courseproject.web.models.dto.ListingRequest;
import com.yanzakharevsky.courseproject.web.models.enums.Category;
import com.yanzakharevsky.courseproject.web.repository.BrandAutoPartRepository;
import com.yanzakharevsky.courseproject.web.repository.UserRepository;
import com.yanzakharevsky.courseproject.web.repository.VehicleRepository;
import com.yanzakharevsky.courseproject.web.service.ListingService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.config.ConfigDataResourceNotFoundException;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.security.Principal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/listings")
public class ListingController{

    private final BrandAutoPartRepository brandRepository;
    private final VehicleRepository vehicleRepository;
    private final ListingService listingService;

    private final TemplateEngine templateEngine;

    @Autowired
    public ListingController(BrandAutoPartRepository brandRepository, VehicleRepository vehicleRepository, ListingService listingService, TemplateEngine templateEngine) {
        this.brandRepository = brandRepository;
        this.vehicleRepository = vehicleRepository;
        this.listingService = listingService;
        this.templateEngine = templateEngine;
    }

    @GetMapping("/add")
    public String showAddListingForm(Model model) {
        List<BrandAutoPart> brands = brandRepository.findAllByOrderByNameAsc();
        List<Vehicle> vehicles = vehicleRepository.findAllByOrderByMakeAscModelAsc();

        model.addAttribute("brands", brands);
        model.addAttribute("vehicles", vehicles);
        model.addAttribute("categories", Category.values());

        if(!model.containsAttribute("listingRequest")) {
            model.addAttribute("listingRequest", new ListingRequest());
        }

        return "create_listing";
    }

    @GetMapping("/{id}")
    public String fishingProductDetails(@PathVariable("id") int id,@RequestParam(value = "errorMessage", required = false) String errorMessage,Model model){
        if (errorMessage != null) {
            model.addAttribute("errorMessage", errorMessage);
        }
        Listing listing=listingService.findListingById(id);
        List<Listing> similar = listingService.findSimilarListings(listing);
        model.addAttribute("listing",listing);
        model.addAttribute("similarListings",similar);
        return "listing_card";

    }

    @PostMapping("/{id}/delete")
    public String deleteListing(@PathVariable("id") int id){
        listingService.deleteListing(id);
        return "redirect:/catalog";
    }

    @GetMapping("/{listingId}/edit")
    public String showEditForm(
            @PathVariable("listingId") int listingId,
            Model model
    ) {
        Listing listing = listingService.findListingById(listingId);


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
        model.addAttribute("listingId", listingId);
        model.addAttribute("dto", dto);

        return "listing_edit";
    }

    @PostMapping("/{listingId}/edit")
    public String editListing(@PathVariable("listingId") int listingId,
                               @Valid @ModelAttribute("dto") ListingRequest dto,
                              BindingResult bindingResult,
                              RedirectAttributes redirectAttributes,
                              Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("brands", brandRepository.findAllByOrderByNameAsc());
            model.addAttribute("vehicles", vehicleRepository.findAllByOrderByMakeAscModelAsc());
            model.addAttribute("categories", Category.values());
            model.addAttribute("listingId", listingId);

            return "listing_edit";
        }

        try{
            listingService.editListing(listingId, dto);
            redirectAttributes.addFlashAttribute("success", "Объявление успешно обновлено!");
        } catch(Exception e){
            redirectAttributes.addFlashAttribute("error", "Ошибка объявления: "+e.getMessage());
        }

        return "redirect:/listings/" + listingId;
    }

    @PostMapping("/add")
    public String addListing( @RequestParam Category category,
            @Valid @ModelAttribute("listingRequest") ListingRequest listingRequest,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes){

        if(bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.listingRequest", bindingResult);
            redirectAttributes.addFlashAttribute("listingRequest", listingRequest);
            return "redirect:/listings/add";
        }

        try{
            listingService.createListing(listingRequest);
            redirectAttributes.addFlashAttribute("successMessage","Объявление успешно добавлено!");
            return "redirect:/listings/add";
        }catch(ConfigDataResourceNotFoundException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/listings/add";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/listings/add";
        }
    }

    @PostMapping("/{id}/toggle-original")
    public String toggleOriginalStatus(
            @PathVariable("id") int id,
            RedirectAttributes redirectAttributes) {

        try {
            listingService.toggleOriginalStatus(id);
            redirectAttributes.addFlashAttribute("success", "Статус успешно изменен");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка: " + e.getMessage());
        }

        return "redirect:/listings/" + id;
    }

    @PostMapping("/{id}/notes")
    public String addToNotes(@PathVariable Long id, RedirectAttributes redirectAttributes, HttpServletRequest request){

        try{
            listingService.addListingToUserNotes(id);
            redirectAttributes.addFlashAttribute("noteSuccess", "Объявление добавлено в заметки");
        } catch (SecurityException e){
            redirectAttributes.addFlashAttribute("noteError", "Необходимо авторизоваться");
            return "redirect:/login";
        }
        return "redirect:/listings/"+id;
    }

    @PostMapping("{id}/notes/remove")
    public String removeFromNotes(@PathVariable Long id, RedirectAttributes redirectAttributes){
        try{
            listingService.removeListingFromUserNotes(id);
            redirectAttributes.addFlashAttribute("noteSuccess","Объявление удалено из заметок");
        } catch(Exception e){
            redirectAttributes.addFlashAttribute("noteError", "Ошибка при удалении из заметок");
        }

        return "redirect:/listings/"+ id;
    }




    








}
