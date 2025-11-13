package com.yanzakharevsky.courseproject.web.service.Impl;

import com.yanzakharevsky.courseproject.web.models.*;
import com.yanzakharevsky.courseproject.web.models.enums.Category;
import com.yanzakharevsky.courseproject.web.repository.ListingRepository;
import com.yanzakharevsky.courseproject.web.service.MainPageService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import jakarta.persistence.criteria.*;
import java.util.ArrayList;
import java.util.List;

@Service
public class MainPageServiceImpl implements MainPageService {

    private final ListingRepository listingRepository;

    public MainPageServiceImpl(ListingRepository listingRepo) {
        this.listingRepository = listingRepo;
    }
}
