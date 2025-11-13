package com.yanzakharevsky.courseproject.web.service;

import com.yanzakharevsky.courseproject.web.models.AutoPart;
import com.yanzakharevsky.courseproject.web.models.Listing;
import com.yanzakharevsky.courseproject.web.models.Vehicle;
import com.yanzakharevsky.courseproject.web.models.dto.ListingRequest;
import com.yanzakharevsky.courseproject.web.models.enums.Category;
import com.yanzakharevsky.courseproject.web.models.enums.EngineType;
import com.yanzakharevsky.courseproject.web.repository.ListingRepository;

import java.util.List;

public interface ListingService {
    void deleteListing(long listingId);

    Listing createListing(ListingRequest listingRequest);

    List<Listing> fidAllListings();

    List<Listing> searchListingsByPartName(String query);

    long getCountByCategory(Category category);

    List<Listing> searchListingByPartNumber(String partNumber);

    List<Listing> searchListingByVin(String vin);

    Listing findListingById(long listingId);

    void editListing(long listingId,ListingRequest dto);

    List<Listing> applyFilters(List<Listing> listings,
                               String partName,
                               String make,
                               String models,
                               Category category,
                               EngineType engineType,
                               Boolean original,
                               String city,
                               Long sellerId,
                               Double priceFrom,
                               Double priceTo);

    void toggleOriginalStatus(long listingId);

    void addListingToUserNotes(Long listingId);

    void removeListingFromUserNotes(Long listingId);

    List<Listing> findSimilarListings(Listing currentListing);

}
