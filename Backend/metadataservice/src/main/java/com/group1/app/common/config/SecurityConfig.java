package com.group1.app.common.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.security.KeyFactory;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Value("${security.jwt.public-key:}")
    private String publicKeyString;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .cors(Customizer.withDefaults())
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/actuator/health",
                                "/actuator/info"
                        ).permitAll()
                        .anyRequest().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
                );

        return http.build();
    }

    /**
     * Convert JWT claims -> Spring authorities
     * - Lấy từ claim "roles": ["ROLE_ADMIN", "ROLE_FRANCHISE_MANAGER", ...]
     * - Đồng thời vẫn support scope/scp nếu sau này bạn dùng OAuth2 scopes
     */
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter scopesConverter = new JwtGrantedAuthoritiesConverter();
        // mặc định đọc scope/scp -> SCOPE_xxx (giữ nguyên ok)

        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            Collection<SimpleGrantedAuthority> roleAuthorities = extractRoleAuthorities(jwt);
            Collection<SimpleGrantedAuthority> scopeAuthorities =
                    scopesConverter.convert(jwt).stream()
                            .map(a -> new SimpleGrantedAuthority(a.getAuthority()))
                            .collect(Collectors.toList());

            // merge roles + scopes
            Collection<GrantedAuthority> merged = new ArrayList<>(roleAuthorities);
            merged.addAll(scopeAuthorities);
            return merged;
        });

        return converter;
    }

    private Collection<SimpleGrantedAuthority> extractRoleAuthorities(Jwt jwt) {
        List<String> roles = jwt.getClaimAsStringList("roles");
        if (roles == null) return List.of();

        // JWT của bạn đã có sẵn "ROLE_..." nên cứ wrap thẳng
        return roles.stream()
                .filter(r -> r != null && !r.isBlank())
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());
    }

    @Bean
    public JwtDecoder jwtDecoder() throws Exception {
        if (publicKeyString == null || publicKeyString.isBlank()) {
            throw new IllegalStateException("security.jwt.public-key is not configured");
        }

        String key = publicKeyString
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "")
                .replaceAll("\\s+", "");

        byte[] keyBytes = Base64.getDecoder().decode(key);
        X509EncodedKeySpec spec = new X509EncodedKeySpec(keyBytes);
        KeyFactory kf = KeyFactory.getInstance("RSA");
        RSAPublicKey rsaPublicKey = (RSAPublicKey) kf.generatePublic(spec);

        return NimbusJwtDecoder.withPublicKey(rsaPublicKey).build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(List.of("*")); // dev only
        config.setAllowedMethods(List.of("GET","POST","PUT","PATCH","DELETE","OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setExposedHeaders(List.of("Authorization"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return NoOpPasswordEncoder.getInstance();
    }

    @Bean
    public UserDetailsService users(
            @Value("${spring.security.user.name:admin}") String adminName,
            @Value("${spring.security.user.password:admin123}") String adminPass,
            @Value("${spring.security.user.roles:ADMIN}") String adminRoles,
            @Value("${spring.security1.user.name:}") String managerName,
            @Value("${spring.security1.user.password:}") String managerPass,
            @Value("${spring.security1.user.roles:MANAGER}") String managerRoles
    ) {
        List<org.springframework.security.core.userdetails.UserDetails> list = new ArrayList<>();

        list.add(User.withUsername(adminName)
                .password(adminPass)
                .roles(adminRoles.split(","))
                .build());

        if (managerName != null && !managerName.isBlank()) {
            list.add(User.withUsername(managerName)
                    .password(managerPass)
                    .roles(managerRoles.split(","))
                    .build());
        }

        return new InMemoryUserDetailsManager(list);
    }
}