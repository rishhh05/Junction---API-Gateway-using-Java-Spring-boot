package in.rishh.junction.management.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Collections;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity){

        httpSecurity
                .csrf(csrf-> csrf.disable())
                .authorizeHttpRequests(it ->
                        it
                                .requestMatchers("/health").permitAll()
                                .requestMatchers("/api/auth/login").permitAll()
                                .requestMatchers("/api/platform/**").hasRole("PLATFORM_ADMIN")
                                .requestMatchers("/api/tenant/**").hasRole("TENANT_ADMIN")
                                .requestMatchers("/api/gateway/**").hasRole("GATEWAY_SERVICE")
                                .anyRequest().authenticated()
                )
                .sessionManagement(session->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .oauth2ResourceServer(oauth->
                        oauth.jwt(jwt->
                                jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())
                        ) // setting our custom authentication converter
                )
        ;

        return httpSecurity.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder (){
        return new BCryptPasswordEncoder();
    }


    @Bean
    public JwtEncoder jwtEncoder(
            @Value("${jwt.secret.key}") String secretKey
            ){
        // converting our String secretKey to a byte array following utf_8 standard charset and then converting it into a secret keu for hmacSHA256 algo
        SecretKey jwtSecret = new SecretKeySpec(
                secretKey.getBytes(StandardCharsets.UTF_8),"HmacSHA256");

        return NimbusJwtEncoder
                .withSecretKey(jwtSecret)
                .algorithm(MacAlgorithm.HS256)
                .build();
    }

    @Bean
    public JwtDecoder jwtDecoder(
            @Value("${jwt.secret.key}") String secretKey
    ){
        SecretKey jwtSecret = new SecretKeySpec(
                secretKey.getBytes(StandardCharsets.UTF_8),"HmacSHA256");
        return NimbusJwtDecoder.withSecretKey(jwtSecret).macAlgorithm(MacAlgorithm.HS256).build();
    }

    public Converter<Jwt, AbstractAuthenticationToken> jwtAuthenticationConverter(){
        return jwt -> {
            String role = jwt.getClaimAsString("role"); // role : claim name to search for

            return new JwtAuthenticationToken(jwt,
                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_"+ role)),
                    jwt.getSubject()); //(JWT, authorities, principal/subject)
        };
    }
}
