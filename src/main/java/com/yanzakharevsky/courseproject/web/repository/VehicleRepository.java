package com.yanzakharevsky.courseproject.web.repository;

import com.yanzakharevsky.courseproject.web.models.Vehicle;
import com.yanzakharevsky.courseproject.web.models.enums.EngineType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    List<Vehicle> findAllByOrderByMakeAscModelAsc();

    @Query("SELECT DISTINCT v.make FROM Vehicle v ORDER BY v.make")
    List<String> findDistinctMakes();

    @Query("SELECT DISTINCT v.model FROM Vehicle v WHERE v.make = :make ORDER BY v.model")
    List<String> findModelsByMake(@Param("make") String make);

    @Query("SELECT DISTINCT v.engineType FROM Vehicle v")
    List<EngineType> findDistinctEngineTypes();

    @Query("SELECT l FROM Vehicle l WHERE l.vin LIKE %:vin%")
    List<Vehicle> findByVin(@Param("vin") String vin);
}
