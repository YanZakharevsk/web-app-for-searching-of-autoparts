package com.yanzakharevsky.courseproject.web.models.enums;


import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;


@Getter
@AllArgsConstructor
public enum Role implements GrantedAuthority {
    ADMIN("Администратор"),
    CLIENT("Клиент"),
    SELLER("Продавец");

    private final String name;


    @Override
    public String getAuthority() {
        return name;
    }
}
