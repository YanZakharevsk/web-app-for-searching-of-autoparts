package com.yanzakharevsky.courseproject.web.models;

import com.yanzakharevsky.courseproject.web.models.enums.Category;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Random;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "autoPart")
public class AutoPart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String partNumber;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "brandId")
    private BrandAutoPart brand;

    @Enumerated(EnumType.STRING)
    private Category category;

    private boolean isOriginal;


    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE, CascadeType.REFRESH, CascadeType.DETACH})
    @JoinTable(
            name = "join_table"
            , joinColumns = @JoinColumn(name = "autoPartId")
            , inverseJoinColumns = @JoinColumn(name = "vehicleId")
    )
    private List<Vehicle> vehicle;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, mappedBy = "autoPart")
    private List<Listing> listings;

    @PrePersist
    protected void onCreate(){
        if(partNumber == null){
            partNumber = generatePartNumber().toString();
        }
    }

    private Long generatePartNumber(){
        Random random = new Random();
        return 1000000000L + random.nextInt(900000000);
    }

}

