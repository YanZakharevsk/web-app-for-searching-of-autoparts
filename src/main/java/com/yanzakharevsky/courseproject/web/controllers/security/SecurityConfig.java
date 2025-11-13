package com.yanzakharevsky.courseproject.web.controllers.security;

import com.yanzakharevsky.courseproject.web.models.enums.Role;
import com.yanzakharevsky.courseproject.web.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import java.io.IOException;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private UserService userService;

    @Bean
    public static PasswordEncoder passwordEncoder() {return new BCryptPasswordEncoder();}

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        // Автоматическое разрешение доступа к статическим ресурсам
                        .requestMatchers("/main.css/**", "/js/**", "/image/**", "/webjars/**", "/favicon.ico").permitAll()


                                .requestMatchers(
                                        "/",
                                        "/login",
                                        "/register/**",
                                        "/search",
                                        "/search/**",
                                        "/api/**",
                                        "/vehicle_brand/**",
                                        "/listings",
                                        "/listings/**",
                                        "/about_us",
                                        "/listings/{id}",
                                        "/catalog",
                                        "/catalog/**",
                                        "/get-models",
                                        "/api/models"
                                ).permitAll()

                                .requestMatchers(HttpMethod.POST, "/listings/*/notes", "/listings/*/notes/remove")
                                .authenticated()

//                        .requestMatchers().hasAuthority(Role.CLIENT.name())
//                        .requestMatchers().hasAnyAuthority(Role.ADMIN.name(),Role.SELLER.name())
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")  // Указываем страницу для входа
                        .loginProcessingUrl("/login")  // URL для обработки входа
                        .failureHandler( customFailureHandler())  // Используем ваш кастомный обработчик ошибок
                        .defaultSuccessUrl("/catalog", true)  // Указываем страницу, на которую перенаправляем после успешного входа
                )
                .logout(logout -> logout
                        .logoutRequestMatcher(new AntPathRequestMatcher("/logout", "GET"))
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .deleteCookies("JSESSIONID")
                        .logoutSuccessUrl("/catalog")
                );
        return http.build();
    }

    @Bean
    public AuthenticationFailureHandler customFailureHandler() {
        return new CustomAuthenticationFailureHandler();
    }


    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }


    public static class CustomAuthenticationFailureHandler extends SimpleUrlAuthenticationFailureHandler {
        @Override
        public void onAuthenticationFailure(HttpServletRequest request,
                                            HttpServletResponse response,
                                            AuthenticationException exception) throws IOException, ServletException {
            if (exception instanceof DisabledException) {

                response.sendRedirect("/login?blocked=true");
            } else {

                response.sendRedirect("/login?error=true");
            }
        }
    }
}
