// java
package com.example.demo.Service;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

@Service
public class CustomOAuth2UserService implements OAuth2UserService<OAuth2UserRequest, OAuth2User> {

    private final DefaultOAuth2UserService delegate = new DefaultOAuth2UserService();

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) {
        OAuth2User oauthUser = delegate.loadUser(userRequest);
        Map<String, Object> attrs = oauthUser.getAttributes();

        Set<GrantedAuthority> mappedAuthorities = new HashSet<>(oauthUser.getAuthorities());

        // Example mapping: grant ROLE_ADMIN if email domain is example.com
        String email = extractEmail(attrs);
        if (email != null && email.endsWith("96@gmail.com")) {
            mappedAuthorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
        } else {
            mappedAuthorities.add(new SimpleGrantedAuthority("ROLE_USER"));
        }

        // pick a primary attribute key (email, id, sub) to be username attribute
        String nameAttributeKey = email != null ? "email" : (attrs.containsKey("id") ? "id" : "sub");

        return new DefaultOAuth2User(mappedAuthorities, attrs, nameAttributeKey);
    }

    private String extractEmail(Map<String, Object> attrs) {
        // common keys: "email", "sub", nested for some providers; adapt as needed
        Object email = attrs.get("email");
        if (email instanceof String) return (String) email;
        return null;
    }
}