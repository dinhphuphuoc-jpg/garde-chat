package edu.utah.uauthorbot.config;

import edu.utah.uauthorbot.filter.JwtAuthenticationFilter;
import edu.utah.uauthorbot.services.UserAuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.boot.web.servlet.RegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class WebSecurityConfig {
    @Value("${settings.cors_origin}")
    String[] corsOriginList;

    @Value("${uauthorbot.security.approvedIframeDomains}")
    private String approvedIframeDomains; // Read property from application

    private final UserAuthService userAuthService;
    private final PasswordEncoder passwordEncoder;
    private final ApiAuthenticationEntryPoint authenticationEntryPoint;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public WebSecurityConfig(
            UserAuthService userAuthService,
            PasswordEncoder passwordEncoder,
            ApiAuthenticationEntryPoint authenticationEntryPoint,
            JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.userAuthService = userAuthService;
        this.passwordEncoder = passwordEncoder;
        this.authenticationEntryPoint = authenticationEntryPoint;
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Autowired
    public void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.userDetailsService(userAuthService).passwordEncoder(passwordEncoder);
    }


    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        // Convert the approvedIframeDomains into a list
        List<String> approvedDomains = Arrays.stream(approvedIframeDomains.split(","))
                .map(String::trim)
                .collect(Collectors.toList());

        // Build frame-ancestors value for Content-Security-Policy
        String frameAncestors = approvedDomains.stream()
                .collect(Collectors.joining(" ")); // Join domains with a space (e.g., "https://trusted-site.com https://another-trusted-site.com")

        http
                .authorizeHttpRequests( (auth) ->
                        auth.requestMatchers("/*.html", "/*.css", "/*.js", "/*.ico", "/*.txt", "/images/**","/assets/**", "/videoViewingLog", "/videoViewingLog/**", "/coordinator", "/coordinator/**", "/chat", "/chat/**", "/login", "/index.html", "/", "/signin/", "/signup/", "/client*", "/home", "/chatapp", "/chatapp/**", "/readme", "/readme/**", "/authorcanvas", "/authorcanvas/**", "/media", "/media/**",
                                        "/LessThan1MB.mp4",
                                        "/optin.html",
                                        "/optout.html",
                                        "/callback", "/callback/**",
                                        "/actuator", "/actuator/**",
                                        "/twilio","/twilio/**",
                                        "/system/info", "/system/readme").permitAll()
                                .requestMatchers("/bots", "/bots/**").hasAnyRole("USER", "ADMIN")
                                .requestMatchers("/llm-models").hasAnyRole("USER", "ADMIN")
                                .requestMatchers("/llm-models/install/**", "/llm-models/uninstall/**").hasAnyRole("ADMIN")

                                .requestMatchers("/changePassword").hasAnyRole("USER", "ADMIN")
                                .requestMatchers("/user","/user/", "/user/**").hasAnyRole("ADMIN")
                                .requestMatchers("/greet/user").hasAnyRole("USER")
                                .requestMatchers("/greet/admin").hasAnyRole("ADMIN")
                                .requestMatchers("/greet/userOrAdmin").hasAnyRole("USER", "ADMIN")
                                .requestMatchers("/dashboard/sessions/count-by-date").hasAnyRole("ADMIN")
                                .requestMatchers("/dashboard/sessions/count-by-date/author").hasAnyRole("USER", "ADMIN")
                                .anyRequest().authenticated()
                )
                .csrf((httpSecurityCsrfConfigurer -> httpSecurityCsrfConfigurer.disable()))
                .sessionManagement(httpSecuritySessionManagementConfigurer -> httpSecuritySessionManagementConfigurer.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling( httpSecurityExceptionHandlingConfigurer -> httpSecurityExceptionHandlingConfigurer.authenticationEntryPoint(authenticationEntryPoint) )
                .cors( cors -> cors.configurationSource( request -> {
                    CorsConfiguration configuration = new CorsConfiguration();
                    configuration.setAllowedOrigins(Arrays.asList(corsOriginList));
                    configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
                    configuration.setAllowedHeaders(Collections.singletonList("*"));
                    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
                    source.registerCorsConfiguration("/**", configuration.applyPermitDefaultValues());
                    return configuration;
                } ) )
                .headers( httpSecurityHeadersConfigurer -> {
                    httpSecurityHeadersConfigurer.contentSecurityPolicy(cspConfig -> cspConfig.policyDirectives("frame-ancestors 'self' " + frameAncestors));

                });

        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public RegistrationBean jwtAuthFilterRegister(JwtAuthenticationFilter filter) {
        FilterRegistrationBean<JwtAuthenticationFilter> registrationBean = new FilterRegistrationBean<>(filter);
        registrationBean.setEnabled(false);
        return registrationBean;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

}