package com.yanzakharevsky.courseproject.web.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "listing")
public class Listing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Double price;

    private String description;

    private LocalDate datePosted;

    private String locationAutoPart;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name="user_id")
    private User seller;

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE, CascadeType.REFRESH, CascadeType.DETACH})
    @JoinTable(
            name="notes",
            joinColumns = @JoinColumn(name = "listingId"),
            inverseJoinColumns = @JoinColumn(name = "clientId")
    )
    private List<User> buyers;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "autoPartId")
    private AutoPart autoPart;


    @OneToMany(cascade = CascadeType.ALL,orphanRemoval = true, mappedBy = "listing")
    private List<ListingImage> listingImages;

    @Transient
    private String priceLabel;

    @PrePersist
    protected void onCreate() {
        datePosted = LocalDate.now();
    }
}
