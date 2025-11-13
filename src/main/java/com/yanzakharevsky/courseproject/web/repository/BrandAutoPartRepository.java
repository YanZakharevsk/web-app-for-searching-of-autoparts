package com.yanzakharevsky.courseproject.web.repository;

import com.yanzakharevsky.courseproject.web.models.BrandAutoPart;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BrandAutoPartRepository extends JpaRepository<BrandAutoPart, Long> {
    List<BrandAutoPart> findAllByOrderByNameAsc();
}
