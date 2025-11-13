package com.yanzakharevsky.courseproject.web.models;

import com.yanzakharevsky.courseproject.web.models.enums.EngineType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "vehicle")
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String vin;

    private String make;

    private String model;

    @Enumerated(EnumType.STRING)
    private EngineType engineType;

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE, CascadeType.REFRESH, CascadeType.DETACH})
    @JoinTable(
            name="join_table"
            ,joinColumns = @JoinColumn(name = "vehicleId")
            ,inverseJoinColumns = @JoinColumn(name = "autoPartId")
    )
    private List<AutoPart> autoParts;
}
