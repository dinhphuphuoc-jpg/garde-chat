package edu.utah.uauthorbot.filter;

import edu.utah.uauthorbot.JwtUtil;
import edu.utah.uauthorbot.exceptions.security.JwtTokenMalformedException;
import edu.utah.uauthorbot.exceptions.security.JwtTokenMissingException;
import edu.utah.uauthorbot.services.AccessTokenService;
import edu.utah.uauthorbot.services.UserAuthService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;


@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserAuthService userAuthService;
    private final AccessTokenService accessTokenService;

    public JwtAuthenticationFilter(
            JwtUtil jwtUtil,
            UserAuthService userAuthService, AccessTokenService accessTokenService){
        this.jwtUtil = jwtUtil;
        this.userAuthService = userAuthService;
        this.accessTokenService = accessTokenService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String header = request.getHeader("Authorization");

        if (header == null || !header.startsWith("HTTP_TOKEN")) {
//            throw new JwtTokenMissingException("No JWT token found in the request headers");
            filterChain.doFilter(request, response);
            return;
        }

        String token = header.substring("HTTP_TOKEN".length() + 1);

        // Optional - verification
        jwtUtil.validateToken(token);
        try {
            accessTokenService.isAccessTokenValidAndWhiteListed(token);
        } catch (Exception e) {
            throw new JwtTokenMissingException("Invalid JWT token");
        }

        String userName = jwtUtil.getUserName(token);

        UserDetails userDetails = userAuthService.loadUserByUsername(userName);

        UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = new UsernamePasswordAuthenticationToken(
                userDetails, null, userDetails.getAuthorities());

        usernamePasswordAuthenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

        if (SecurityContextHolder.getContext().getAuthentication() == null) {
            SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);
        }

        filterChain.doFilter(request, response);
    }

}