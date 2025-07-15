package com.ansh.ConferenceManagementSystem.config;

import com.ansh.ConferenceManagementSystem.security.JwtAuthenticationEntryPoint;
import com.ansh.ConferenceManagementSystem.security.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import javax.sql.DataSource;

@Configuration
@EnableMethodSecurity(prePostEnabled = true)
public class WebSecurityConfig {

    @Autowired
    private JwtAuthenticationEntryPoint point;

    @Autowired
    @Lazy
    private JwtAuthenticationFilter filter;

    @Bean
    public UserDetailsManager userDetailsManager(DataSource dataSource) {
        JdbcUserDetailsManager jdbcUserDetailsManager = new JdbcUserDetailsManager(dataSource);

        jdbcUserDetailsManager.setUsersByUsernameQuery(
                "SELECT username, password, enabled FROM users WHERE username=?"
        );

        jdbcUserDetailsManager.setAuthoritiesByUsernameQuery(
                "SELECT u.username, a.name AS authority " +
                        "FROM users u " +
                        "JOIN users_authorities ua ON u.user_id = ua.username_id " +
                        "JOIN authority a ON ua.authority_id = a.authority_id " +
                        "WHERE u.username = ?"
        );

        return jdbcUserDetailsManager;
    }

    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration builder) throws Exception {
        return builder.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(configurer -> configurer
                        // SuperAdmin Endpoints
//                .requestMatchers(HttpMethod.POST, "/superadmin/admin").hasRole("SUPERADMIN")
//                  .requestMatchers(HttpMethod.GET, "/superadmin/admin").hasRole("SUPERADMIN")
//                .requestMatchers(HttpMethod.GET, "/superadmin/admin/**").hasRole("SUPERADMIN")
//                .requestMatchers(HttpMethod.DELETE, "/superadmin/admin/**").hasRole("SUPERADMIN")

                // Admin Endpoints
//                .requestMatchers(HttpMethod.POST, "/admin/candidates").hasRole("ADMIN")  // Create candidate
//                .requestMatchers(HttpMethod.GET, "/admin/candidates").hasRole("ADMIN")  // Get all candidates
//                .requestMatchers(HttpMethod.GET, "/admin/candidates/**").hasRole("ADMIN")  // Get candidate by ID
//                .requestMatchers(HttpMethod.PUT, "/admin/candidates/**").hasRole("ADMIN")  // Update candidate
//                .requestMatchers(HttpMethod.DELETE, "/admin/candidates/**").hasRole("ADMIN")  // Delete candidate
//                        .requestMatchers(HttpMethod.POST, "/admin/clientadmin").hasRole("ADMIN")  //Create Client Admin
//                        .requestMatchers(HttpMethod.PUT, "/admin/clientadmin/**").hasRole("ADMIN") //Update Client Admin
//                        .requestMatchers(HttpMethod.POST, "/admin/conferences").hasRole("ADMIN")  //Create Conferences

                // Candidates Endpoints
//                .requestMatchers(HttpMethod.GET, "/candidate/conferences").hasRole("CANDIDATE") // View conferences
//                .requestMatchers(HttpMethod.POST, "/register/**").hasRole("CANDIDATE")
//                .requestMatchers(HttpMethod.GET, "/candidate/details").hasRole("CANDIDATE")
//                .requestMatchers(HttpMethod.PUT, "/candidate/update").hasRole("CANDIDATE")

                //Client Admin Endpoints
//                        .requestMatchers(HttpMethod.GET, "/clientadmin/conferences").hasRole("CLIENTADMIN")  //View Assigned Conferences

                        //Misc
                        .requestMatchers(HttpMethod.POST,"/auth/login").permitAll()
                        .requestMatchers("/swagger-ui/**").permitAll()  // Allow access to Swagger UI
                        .requestMatchers("/v3/api-docs/**").permitAll() // Allow access to API docs (Swagger JSON)
                                .requestMatchers("/configuration/**").permitAll()
                        .anyRequest().authenticated()
        ).exceptionHandling(ex -> ex.authenticationEntryPoint(point))
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        // Enable HTTP Basic Auth
        http.httpBasic(Customizer.withDefaults());

        // Disable CSRF (for testing, enable in production)
        http.csrf(csrf -> csrf.disable());
        http.cors(Customizer.withDefaults());


        http.addFilterBefore(filter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
