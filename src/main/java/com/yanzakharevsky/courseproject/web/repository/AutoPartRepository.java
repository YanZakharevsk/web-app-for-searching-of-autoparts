package com.yanzakharevsky.courseproject.web.repository;

import com.yanzakharevsky.courseproject.web.models.AutoPart;
import com.yanzakharevsky.courseproject.web.models.Listing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AutoPartRepository extends JpaRepository<AutoPart, Long> {

    @Query("SELECT l FROM AutoPart l WHERE l.partNumber LIKE %:partNumber%")
    List<AutoPart> findByPartNumber(@Param("partNumber") String partNumber);
}
