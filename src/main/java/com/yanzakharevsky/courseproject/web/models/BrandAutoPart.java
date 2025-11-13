package com.yanzakharevsky.courseproject.web.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "brand")
public class BrandAutoPart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String logotype;

    @OneToMany(cascade = CascadeType.REMOVE, mappedBy = "brand")
    private List<AutoPart> autoParts;
}
