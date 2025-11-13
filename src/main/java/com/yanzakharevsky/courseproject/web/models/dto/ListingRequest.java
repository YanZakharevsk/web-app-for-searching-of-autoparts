package com.yanzakharevsky.courseproject.web.models.dto;

import com.yanzakharevsky.courseproject.web.models.enums.Category;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class ListingRequest {
    @NotBlank(message = "Необходимо ввести название")
    private String partName;
    private Long brandId;
    private Category category;
    private List<Long> vehicleIds;
    private double price;
    @NotBlank(message = "Необходимо заполнить описание")
    private String description;
    @NotBlank(message = "Необходимо выбрать местоположение")
    private String location;
    @Size(max = 10000, message = "URL изображения слишком длинный")
    private List<String> imageUrls;
}

