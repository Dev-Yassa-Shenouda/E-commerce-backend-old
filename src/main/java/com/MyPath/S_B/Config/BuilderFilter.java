package com.MyPath.S_B.Config;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class BuilderFilter extends OncePerRequestFilter {
    @Autowired
    private JwtHelper jwtHelper;
    @Autowired
    private UserDetails_Service userDetails_Service;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,  FilterChain filterChain) throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response); // If the Authorization header is missing or doesn't start with "Bearer ", continue the filter chain without authentication
            return;
        }
        String token = authHeader.substring(7);
        String numGmail = jwtHelper.ExtractFromToken(token, Claims::getSubject);
        if (numGmail != null) {

            UserDetails userDetails = userDetails_Service.loadUserByUsername(numGmail);
            if (!userDetails.isEnabled()) {
                SecurityContextHolder.clearContext();
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Account is not verified");
                return;
            }


            boolean isTokenValid = jwtHelper.isTokenValid(token, userDetails);
            if (isTokenValid) {
                // Create an authentication token with the user details and authorities
                var authToken = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                // Set the details of the authentication token as the current request session ip
                authToken.setDetails(new WebAuthenticationDetails(request));
                // مكان ثابت بحفظ فيه اليوزر ديتاليز بعد ما اتأكدنا من التوكن
                // auth = ..getAuthentication() >> object pre  = auth.getPrincipal() >> password = auth.getCredentials() >> roles = auth.getAuthorities()
                SecurityContextHolder.getContext().setAuthentication(authToken);
                System.out.println("do filter: " + SecurityContextHolder.getContext().getAuthentication().getPrincipal().toString());

            }

        }

         filterChain.doFilter(request, response);
         System.out.println("end do filtjkbkjer: " + SecurityContextHolder.getContext().getAuthentication());
    }
}
