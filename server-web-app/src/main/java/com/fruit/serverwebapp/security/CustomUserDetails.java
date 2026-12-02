package com.fruit.serverwebapp.security;

import com.fruit.serverwebapp.model.Role;
import com.fruit.serverwebapp.model.User;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NullMarked;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@RequiredArgsConstructor
public class CustomUserDetails implements UserDetails {

    private final User user;

    public Long getId() {
        return user.getId();
    }

    @Override
    @NullMarked
    public String getUsername() {
        return user.getLogin();
    }

    @Override
    public String getPassword() {
        return user.getPasswordHash();
    }

    public Role getRole() {
        return user.getRole();
    }

    @Override
    @NullMarked
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof CustomUserDetails other
                && getUsername().equals(other.getUsername());
    }

    @Override
    public int hashCode() {
        return getUsername().hashCode();
    }
}
