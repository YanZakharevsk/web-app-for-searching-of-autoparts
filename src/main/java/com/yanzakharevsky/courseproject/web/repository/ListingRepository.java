package com.yanzakharevsky.courseproject.web.repository;

import com.yanzakharevsky.courseproject.web.models.AutoPart;
import com.yanzakharevsky.courseproject.web.models.Listing;
import com.yanzakharevsky.courseproject.web.models.enums.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ListingRepository extends JpaRepository<Listing, Long> {

    @Query("SELECT l FROM Listing l WHERE LOWER(l.autoPart.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Listing> findByAutoPartNameContainingIgnoreCase(@Param("name") String name);

    List<Listing> findAll(Specification<Listing> spec);
    List<Listing> findAll();

    @Query("SELECT DISTINCT l.locationAutoPart FROM Listing l")
    List<String> findDistinctLocationAutoPart();

    Page <Listing> findAllByOrderByDatePostedDesc(PageRequest pageRequest);

    Long countByAutoPartCategory(Category category);


}
