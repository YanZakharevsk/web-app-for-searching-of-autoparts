package com.yanzakharevsky.courseproject.web.service.Impl;

import com.yanzakharevsky.courseproject.web.controllers.security.SecurityUtil;
import com.yanzakharevsky.courseproject.web.models.*;
import com.yanzakharevsky.courseproject.web.models.dto.ListingRequest;
import com.yanzakharevsky.courseproject.web.models.enums.Category;
import com.yanzakharevsky.courseproject.web.models.enums.EngineType;
import com.yanzakharevsky.courseproject.web.repository.*;
import com.yanzakharevsky.courseproject.web.service.ListingService;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ListingServiceImpl extends SecurityUtil implements ListingService {

    private final ListingRepository listingRepository;
    private final AutoPartRepository autoPartRepository;
    private final BrandAutoPartRepository brandAutoPartRepository;
    private final VehicleRepository vehicleRepository;
    private final UserRepository userRepository;
    private final ListingImageRepository listingImageRepository;

    private static final Logger log = LoggerFactory.getLogger(ListingServiceImpl.class);

    @Autowired
    public ListingServiceImpl(ListingRepository listingRepository,
                              BrandAutoPartRepository brandAutoPartRepository,
                              AutoPartRepository autoPartRepository,
                              VehicleRepository vehicleRepository,
                              UserRepository userRepository,
                              ListingImageRepository listingImageRepository) {
        super(userRepository);
        this.listingRepository = listingRepository;
        this.brandAutoPartRepository = brandAutoPartRepository;
        this.autoPartRepository = autoPartRepository;
        this.vehicleRepository = vehicleRepository;
        this.userRepository = userRepository;
        this.listingImageRepository = listingImageRepository;
    }

    @Override
    public List<Listing> fidAllListings() {
        return listingRepository.findAll();
    }

    @Override
    public void deleteListing(long listingId) {
        listingRepository.deleteById(listingId);
    }

    @Override
    public Listing createListing(ListingRequest listingRequest) {
        User seller = getSessionUser();

        BrandAutoPart brand = brandAutoPartRepository.findById(listingRequest.getBrandId())
                .orElseThrow(() -> new RuntimeException("Brand not found"));

        List<Vehicle> vehicles = vehicleRepository.findAllById(listingRequest.getVehicleIds());
        if (vehicles.isEmpty()) {
            throw new IllegalArgumentException("Запчасть не найдена");
        }

        AutoPart autoPart = new AutoPart();
        autoPart.setName(listingRequest.getPartName());
        autoPart.setBrand(brand);
        autoPart.setCategory(listingRequest.getCategory());
        autoPart.setVehicle(vehicles);
        autoPart = autoPartRepository.save(autoPart);

        Listing listing = new Listing();
        listing.setPrice(listingRequest.getPrice());
        listing.setDescription(listingRequest.getDescription());
        listing.setLocationAutoPart(listingRequest.getLocation());
        listing.setSeller(seller);
        listing.setAutoPart(autoPart);

        Listing savedListing = listingRepository.save(listing);
        saveListingImages(savedListing, listingRequest.getImageUrls());

        return savedListing;
    }

    @Override
    public void editListing(long listingId, ListingRequest dto) {
        Listing listing = listingRepository.findById(listingId).orElseThrow(() -> new EntityNotFoundException("Объявление не найдено"));

        AutoPart autoPart = listing.getAutoPart();

        autoPart.setName(dto.getPartName());
        autoPart.setCategory(dto.getCategory());
        autoPart.setOriginal(autoPart.isOriginal());

        BrandAutoPart brand = brandAutoPartRepository.findById(dto.getBrandId()).orElseThrow(() -> new RuntimeException("Бренд не найден"));
        autoPart.setBrand(brand);

        List<Vehicle> vehicles = vehicleRepository.findAllById(dto.getVehicleIds());
        autoPart.setVehicle(vehicles);

        listing.setPrice(dto.getPrice());
        listing.setDescription(dto.getDescription());
        listing.setLocationAutoPart(dto.getLocation());

        updateListingImages(listing, dto.getImageUrls());

        listingRepository.save(listing);
    }

    private void saveListingImages(Listing listing, List<String> imageUrls) {
        List<ListingImage> images = new ArrayList<>();

        if (imageUrls != null && !imageUrls.isEmpty()) {
            images = imageUrls.stream()
                    .filter(url -> url != null && !url.trim().isEmpty())
                    .map(url -> {
                        ListingImage image = new ListingImage();
                        image.setImageUrl(url);
                        image.setListing(listing);
                        return image;
                    })
                    .collect(Collectors.toList());
        } else {
            ListingImage defaultImage = new ListingImage();
            defaultImage.setImageUrl("https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSsaDMsFeDTcJlSu4oNH3MX5QdJKabUcZAxPg&s");
            defaultImage.setListing(listing);
            images.add(defaultImage);
        }

        listingImageRepository.saveAll(images);
        listing.setListingImages(images);
    }

    private void updateListingImages(Listing listing, List<String> newImageUrls) {

        List<ListingImage> existingImages = listing.getListingImages();
        List<String> existingUrls = existingImages.stream()
                .map(ListingImage::getImageUrl)
                .collect(Collectors.toList());


        existingImages.removeIf(image -> !newImageUrls.contains(image.getImageUrl()));

        newImageUrls.stream()
                .filter(url -> !existingUrls.contains(url))
                .forEach(url -> {
                    ListingImage image = new ListingImage();
                    image.setImageUrl(url);
                    image.setListing(listing);
                    listingImageRepository.save(image);
                });

        if (newImageUrls == null || newImageUrls.isEmpty()) {
            ListingImage defaultImage = new ListingImage();
            defaultImage.setImageUrl("https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSsaDMsFeDTcJlSu4oNH3MX5QdJKabUcZAxPg&s");
            defaultImage.setListing(listing);
            listingImageRepository.save(defaultImage);
        }
    }

    @Override
    public List<Listing> searchListingsByPartName(String query) {
        return listingRepository.findByAutoPartNameContainingIgnoreCase(query);
    }

    @Override
    public List<Listing> searchListingByPartNumber(String partNumber) {
        if (isNullOrEmpty(partNumber)) {
            return Collections.emptyList();
        }
        List<Listing> listings = listingRepository.findAll();

        return listings.stream().filter(listing -> isNullOrEmpty(partNumber) ||
                containsIgnoreCase(listing.getAutoPart().getPartNumber(), partNumber)).collect(Collectors.toList());
    }

    @Override
    public List<Listing> searchListingByVin(String vin) {
        if (isNullOrEmpty(vin)) {
            return Collections.emptyList();
        }

        List<Listing> listings = listingRepository.findAll();

        return listings.stream()
                .filter(listing -> listing != null
                        && listing.getAutoPart() != null
                        && listing.getAutoPart().getVehicle() != null)
                .filter(listing -> listing.getAutoPart().getVehicle().stream()
                        .anyMatch(vehicle -> vehicle != null
                                && !isNullOrEmpty(vehicle.getVin())
                                && containsIgnoreCase(vehicle.getVin(), vin)))
                .collect(Collectors.toList());
    }

    @Override
    public List<Listing> applyFilters(List<Listing> listings,
                                      String partName,
                                      String make,
                                      String model,
                                      Category category,
                                      EngineType engineType,
                                      Boolean original,
                                      String city,
                                      Long sellerId,
                                      Double priceFrom,
                                      Double priceTo) {




        return listings.stream()
                .filter(listing -> listing.getAutoPart() != null)

                .filter(listing -> isNullOrEmpty(partName) ||
                        containsIgnoreCase(listing.getAutoPart().getName(), partName))

                .filter(listing -> isNullOrEmpty(make) ||
                        hasVehicleMake(listing.getAutoPart(), make))

                .filter(listing -> isNullOrEmpty(model) ||
                        hasVehicleModel(listing.getAutoPart(), model))

                .filter(listing -> category == null ||
                        category.equals(listing.getAutoPart().getCategory()))

                .filter(listing -> engineType == null ||
                        hasEngineType(listing.getAutoPart(), engineType))

                .filter(listing -> original == null ||
                        original.equals(listing.getAutoPart().isOriginal()))

                .filter(listing -> isNullOrEmpty(city) ||
                        equalsIgnoreCase(listing.getLocationAutoPart(), city))

                .filter(listing -> sellerId == null ||
                        (listing.getSeller() != null &&
                                sellerId.equals(listing.getSeller().getId())))

                .filter(listing -> (priceFrom == null ||
                        (listing.getPrice() != null &&
                                listing.getPrice() >= priceFrom)) &&
                        (priceTo == null ||
                                (listing.getPrice() != null &&
                                        listing.getPrice() <= priceTo)))
                .collect(Collectors.toList());
    }


    private boolean isNullOrEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    private boolean containsIgnoreCase(String source, String search) {
        return source != null && search != null &&
                source.toLowerCase().contains(search.toLowerCase());
    }

    private boolean equalsIgnoreCase(String str1, String str2) {
        return str1 != null && str2 != null &&
                str1.equalsIgnoreCase(str2);
    }

    private boolean hasVehicleMake(AutoPart autoPart, String make) {
        return autoPart.getVehicle() != null &&
                autoPart.getVehicle().stream()
                        .filter(Objects::nonNull)
                        .anyMatch(v -> equalsIgnoreCase(v.getMake(), make));
    }

    private boolean hasVehicleModel(AutoPart autoPart, String model) {
        return autoPart.getVehicle() != null &&
                autoPart.getVehicle().stream()
                        .filter(Objects::nonNull)
                        .anyMatch(v -> equalsIgnoreCase(v.getModel(), model));
    }

    private boolean hasEngineType(AutoPart autoPart, EngineType engineType) {
        return autoPart.getVehicle() != null &&
                autoPart.getVehicle().stream()
                        .filter(Objects::nonNull)
                        .anyMatch(v -> engineType.equals(v.getEngineType()));
    }

    @Override
    public long getCountByCategory(Category category) {
        return listingRepository.countByAutoPartCategory(category);
    }

    @Override
    public Listing findListingById(long listingId){
        Listing listing = listingRepository.findById(listingId).get();
        return listing;
    }

    @Override
    public void toggleOriginalStatus(long listingId) {
        Listing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new EntityNotFoundException("Объявление не найдено"));

        AutoPart autoPart = listing.getAutoPart();
        autoPart.setOriginal(!autoPart.isOriginal());

        listingRepository.save(listing);
    }

    @Override
    public void addListingToUserNotes(Long listingId){
        User user = getSessionUser();
        if (user == null) {
            throw new SecurityException("Требуется авторизация");
        }
        Listing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new EntityNotFoundException("Объявление не найдено"));

        if(!user.getNotesListing().contains(listing)){
            user.getNotesListing().add(listing);
            userRepository.save(user);
        }
    }

    @Override
    public void removeListingFromUserNotes(Long listingId){
        User user = getSessionUser();
        Listing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new EntityNotFoundException("Объявление не найдено"));

        user.getNotesListing().remove(listing);
        userRepository.save(user);
    }

    public List<Listing> findSimilarListings(Listing current) {
        AutoPart currentAutoPart = current.getAutoPart();

        return listingRepository.findAll().stream()
                .filter(listing ->
                        !listing.getId().equals(current.getId()) &&
                                listing.getAutoPart() != null &&
                                isSameCategory(listing.getAutoPart(), currentAutoPart) &&
                                hasMatchingVehicles(
                                        listing.getAutoPart().getVehicle(),
                                        currentAutoPart.getVehicle()
                                )
                )
                .sorted(Comparator
                        .comparing((Listing l) -> !l.getAutoPart().isOriginal())
                        .thenComparing(Listing::getPrice)
                )
                .peek(listing -> setPriceLabel(listing, current.getPrice()))
                .collect(Collectors.toList());
    }

    private boolean isSameCategory(AutoPart p1, AutoPart p2) {
        return p1.getCategory().equals(p2.getCategory());
    }

    private boolean hasMatchingVehicles(List<Vehicle> v1, List<Vehicle> v2) {
        return v1.stream().anyMatch(vehicle1 ->
                v2.stream().anyMatch(vehicle2 ->
                        vehicle1.getMake().equalsIgnoreCase(vehicle2.getMake()) &&
                                vehicle1.getModel().equalsIgnoreCase(vehicle2.getModel())
                )
        );
    }

    private void setPriceLabel(Listing listing, double currentPrice) {
        double price = listing.getPrice();
        String label;

        if (price < currentPrice) label = "Дешевле";
        else if (price > currentPrice) label = "Дороже";
        else label = "Та же цена";

        listing.setPriceLabel(label);
    }
}
