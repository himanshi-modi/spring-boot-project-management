package com.app.SpringbootApplication.infrastructure.security;

import com.app.SpringbootApplication.domain.model.User;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;



public class CustomUserDetails implements UserDetails {

    private User user;

    public CustomUserDetails(User user) {
        this.user=user;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singletonList(
                new SimpleGrantedAuthority("ROLE_" + user.getRole().name())
        );
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getEmail(); // login with email
    }

    @Override
    public boolean isAccountNonExpired() {
        return true; // you don't track this yet
    }

    @Override
    public boolean isAccountNonLocked() {
        return true; // you don't track lock status yet
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true; // you don't track this yet
    }

    @Override
    public boolean isEnabled() {
        return user.isActive(); // use your active field
    }

    // Optional (good practice)
    public User getUser() {
        return user;
    }
}
