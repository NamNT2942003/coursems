package com.example.coursems.security.principal;



import com.example.coursems.entities.Role;
import com.example.coursems.entities.User;
import com.example.coursems.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;


import java.util.Collection;
import java.util.List;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Username " + username + " không tồn tại"));

        return CustomUserDetails.builder()
                .username(user.getUsername())
                .password(user.getPasswordHash())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .enabled(user.getIsActive())
                .authorities(mapRoleToGrantedAuthority(user.getRole()))
                .build();
    }

    private Collection<? extends GrantedAuthority> mapRoleToGrantedAuthority(Role role) {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }
}