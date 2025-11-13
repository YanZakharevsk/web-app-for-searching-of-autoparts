package com.yanzakharevsky.courseproject.web.controllers;

import com.yanzakharevsky.courseproject.web.models.AutoPart;
import com.yanzakharevsky.courseproject.web.models.Listing;
import com.yanzakharevsky.courseproject.web.models.User;
import com.yanzakharevsky.courseproject.web.models.Vehicle;
import com.yanzakharevsky.courseproject.web.models.enums.Category;
import com.yanzakharevsky.courseproject.web.models.enums.EngineType;
import com.yanzakharevsky.courseproject.web.models.enums.Role;
import com.yanzakharevsky.courseproject.web.repository.ListingRepository;
import com.yanzakharevsky.courseproject.web.repository.VehicleRepository;
import com.yanzakharevsky.courseproject.web.repository.UserRepository;
import com.yanzakharevsky.courseproject.web.service.ListingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.SessionAttributes;
import org.springframework.web.bind.support.SessionStatus;

import java.util.Arrays;
import java.util.List;

@Controller
@SessionAttributes({"partName", "make", "model", "category", "engineType", "original", "city", "seller", "priceFrom", "priceTo", "partNumber", "vin"})
public class MainPageController {

    private final ListingService listingService;
    private final ListingRepository listingRepo;
    private final VehicleRepository vehicleRepo;
    private final UserRepository userRepo;

    private static final Logger log = LoggerFactory.getLogger(MainPageController.class);

    @Autowired
    public MainPageController(ListingService listingService,
                              ListingRepository listingRepo,
                              VehicleRepository vehicleRepo,
                              UserRepository userRepo) {
        this.listingService = listingService;
        this.listingRepo = listingRepo;
        this.vehicleRepo = vehicleRepo;
        this.userRepo = userRepo;
    }

    @GetMapping("/catalog/search")
    public String searchListingsByPartName(@RequestParam(value = "query") String query, Model model) {
        List<Listing> listings = listingService.searchListingsByPartName(query);
        model.addAttribute("listings", listings);
        addCommonAttributes(model);
        return "mainpage";
    }

    @GetMapping("/catalog/search/number")
    public String searchListingByPartNumber(@RequestParam(value="partNumber") String partNumber, Model model){
        List<Listing> listings = listingService.searchListingByPartNumber(partNumber);
        addCommonAttributes(model);
        model.addAttribute("listings",listings);
        return "mainpage";
    }

    @GetMapping("/catalog/search/vin")
    public String searchListingByVin(@RequestParam(value="vin", required = false) String vin, Model model){
        List<Listing> listings = listingService.searchListingByVin(vin);
        addCommonAttributes(model);
        model.addAttribute("listings",listings);
        return "mainpage";
    }

    @GetMapping("/catalog/byCategory")
    public String filterByCategory(@RequestParam(value="category", required = false) Category category, Model model){
        List<Listing> listings = listingService.fidAllListings();
        listings = listingService.applyFilters(listings, null,null,null,category,null,null,null,null,null,null);
        addCommonAttributes(model);
        model.addAttribute("listings", listings);
        return "/mainpage";
    }

    @GetMapping("/catalog")
    public String getMainPageForm(@RequestParam(value = "partName", required = false) String partName,
                                  @RequestParam(value = "make", required = false) String make,
                                  @RequestParam(value = "model", required = false) String model,
                                  @RequestParam(value = "category", required = false) Category category,
                                  @RequestParam(value = "engineType", required = false) EngineType engineType,
                                  @RequestParam(value = "original", required = false) Boolean original,
                                  @RequestParam(value = "city", required = false) String city,
                                  @RequestParam(value = "seller", required = false) Long sellerId,
                                  @RequestParam(value = "priceFrom", required = false) Double priceFrom,
                                  @RequestParam(value = "priceTo", required = false) Double priceTo,
                                  Model modelAttribute) {

        updateModelAttribute(modelAttribute, partName, make, model, category,
                engineType, original, city, sellerId, priceFrom, priceTo, null, null);
        List<Listing> listings = listingService.fidAllListings();
        listings = listingService.applyFilters(listings, partName, make, model,
                category, engineType, original, city, sellerId, priceFrom, priceTo);




        addCommonAttributes(modelAttribute);

        modelAttribute.addAttribute("listings", listings);

        return "/mainpage";
    }

    private void addCommonAttributes(Model model) {
        model.addAttribute("popularCategories", Category.getFirst10Categories());
        model.addAttribute("categories", Arrays.asList(Category.values()));
        model.addAttribute("cities", listingRepo.findDistinctLocationAutoPart());
        model.addAttribute("sellers", userRepo.findByRole(Role.SELLER));
        model.addAttribute("makes", vehicleRepo.findDistinctMakes());
        model.addAttribute("engineTypes", vehicleRepo.findDistinctEngineTypes());
    }

    public void updateModelAttribute(Model model, String partName, String make, String modelParam,
                                     Category category, EngineType engineType, Boolean original,
                                     String city, Long sellerId, Double priceFrom, Double priceTo,
                                     String partNumber, String vin) {
        if (partName != null) model.addAttribute("partName", partName);
        model.addAttribute("make", make);
        model.addAttribute("model", modelParam);
        model.addAttribute("category", category);
        model.addAttribute("engineType", engineType);
        model.addAttribute("original", original);
        model.addAttribute("seller", sellerId);
        model.addAttribute("priceFrom", priceFrom);
        model.addAttribute("priceTo", priceTo);
        if (partNumber != null) model.addAttribute("partNumber", partNumber);
        if (vin != null) model.addAttribute("vin", vin);
    }

    @GetMapping("catalog/resetFilters")
    public String resetFilters(SessionStatus sessionStatus) {
        sessionStatus.setComplete();
        return "redirect:/catalog";
    }

    @GetMapping("/api/models")
    @ResponseBody
    public ResponseEntity<List<String>> getModels(@RequestParam String make) {
        log.info("Fetching models for make: {}", make);
        List<String> models = vehicleRepo.findModelsByMake(make);
        return ResponseEntity.ok(models);
    }

    @GetMapping("/about_us")
    public String loadPageWithInformation(){
        return "about_us";
    }
}