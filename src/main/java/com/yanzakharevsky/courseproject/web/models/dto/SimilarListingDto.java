package com.yanzakharevsky.courseproject.web.models.dto;

import com.yanzakharevsky.courseproject.web.models.AutoPart;
import com.yanzakharevsky.courseproject.web.models.ListingImage;
import lombok.Data;


import java.math.BigDecimal;
import java.util.List;

@Data
public class SimilarListingDto {
    private Long id;
    private List<ListingImage> listingImages;
    private boolean original;
    private String priceStatus;
    private AutoPart autoPart;
    private BigDecimal price;
}
