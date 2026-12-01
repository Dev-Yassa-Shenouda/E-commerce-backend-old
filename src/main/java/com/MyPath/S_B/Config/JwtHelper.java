package com.MyPath.S_B.Config;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

@Component
public class JwtHelper {
    @Value("${jwt.secret}")
    private String secret;

    public String CreateToken(UserDetails userDetails) {
        Map<String, Object> Claims = new HashMap<>();
        return CreateToken(Claims, userDetails);
    }

    public String CreateToken(Map<String, Object> Claims, UserDetails userDetails) {
        return Jwts.builder()
                .claims(Claims)
                .subject(userDetails.getUsername())
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + 1000L * 60 * 60 * 24 *365 * 3)) // 3 years
                .signWith(getSignKey())
                .compact();
    }

    private Key getSignKey() {
        byte[] KeyByte = Decoders.BASE64.decode(secret);
        return Keys.hmacShaKeyFor(KeyByte);
    }




    public <T> T ExtractFromToken(String token, Function<Claims, T> ClaimsResolver) {
        final Claims c = ExtractAllClaims(token);
        return ClaimsResolver.apply(c);
    }

    private Claims ExtractAllClaims(String token) {
        return Jwts.parser()
                .setSigningKey(getSignKey())
                .build()
                .parseClaimsJws(token)
                .getBody()
                ;
    }

    public boolean isTokenExpire(String token) {
        return ExtractFromToken(token, Claims::getExpiration).before(new Date(System.currentTimeMillis()));
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        return Objects.equals(
                ExtractFromToken(token, Claims::getSubject)
                , userDetails.getUsername())
                &&
                !isTokenExpire(token);
    }

}
