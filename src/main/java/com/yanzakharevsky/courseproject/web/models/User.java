package com.yanzakharevsky.courseproject.web.models;

import com.yanzakharevsky.courseproject.web.controllers.validation.ClientValidationGroup;
import com.yanzakharevsky.courseproject.web.controllers.validation.SellerValidationGroup;
import com.yanzakharevsky.courseproject.web.models.enums.Role;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.lang.annotation.Target;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "user_entity")
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotEmpty(groups = {ClientValidationGroup.class, SellerValidationGroup.class}, message = "Логин не может быть пустым.")
    @Size(groups = {ClientValidationGroup.class, SellerValidationGroup.class}, min = 3, max = 20, message = "Логин должен быть от 3 до 20 символов.")
    private String login;

    @NotBlank(groups = {ClientValidationGroup.class, SellerValidationGroup.class}, message = "Пароль не может быть пустым.")
    @Size(groups = {ClientValidationGroup.class, SellerValidationGroup.class}, min = 6, message = "Пароль должен быть минимум 6 символов.")
    private String password;

    @Enumerated(EnumType.STRING)
    private Role role;

    @NotBlank(groups = SellerValidationGroup.class, message = "Название не может быть пустым.")
    private String organizationName;

    @NotBlank(groups = SellerValidationGroup.class, message = "Номер телефона не может быть пустым.")
    @Pattern(regexp = "\\(\\d{2}\\) \\d{3}-\\d{2}-\\d{2}",
            message = "Телефон должен быть в формате (XX) XXX-XX-XX",
            groups = SellerValidationGroup.class)
    private String phoneNumber;

    @NotBlank(groups = SellerValidationGroup.class, message = "Email не может быть пустым.")
    @Email(groups = SellerValidationGroup.class, message = "Введите корректный email.")
    private String email;

    private Boolean enabled = true;

    private double rating;


    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, mappedBy = "seller")
    private List<Listing> listings;

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE, CascadeType.REFRESH, CascadeType.DETACH})
    @JoinTable(
            name = "notes",
            joinColumns = @JoinColumn(name = "clientId"),
            inverseJoinColumns = @JoinColumn(name = "listingId")
    )
    private List<Listing> notesListing;

    public User(String login, String password) {
        this.login = login;
        this.password = password;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singleton(new SimpleGrantedAuthority(role.name()));
    }

    @Override
    public String getUsername() {
        return login;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public boolean isEnabled(){
        return enabled;
    }

}