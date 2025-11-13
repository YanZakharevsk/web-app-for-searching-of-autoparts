package com.yanzakharevsky.courseproject.web.service.Impl;

import com.yanzakharevsky.courseproject.web.models.BrandAutoPart;
import com.yanzakharevsky.courseproject.web.repository.BrandAutoPartRepository;
import com.yanzakharevsky.courseproject.web.service.BrandAutoPartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BrandAutoPartServiceImpl implements BrandAutoPartService {

    private BrandAutoPartRepository brandAutoPartRepository;
    @Autowired
    public BrandAutoPartServiceImpl(BrandAutoPartRepository brandAutoPartRepository) {
        this.brandAutoPartRepository = brandAutoPartRepository;
    }

    @Override
    public List<BrandAutoPart> findAllBrand() {
        List<BrandAutoPart> brandAutoParts = brandAutoPartRepository.findAll();
        return brandAutoParts;
    }
}
