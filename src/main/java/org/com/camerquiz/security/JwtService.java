package org.com.camerquiz.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

import static org.com.camerquiz.logging.SecurityAuditListener.AUDIT;

@Service
public class JwtService {

    private final SecretKey secretKey;

    private final long expiration;


    public JwtService(

            @Value("${app.jwt.secret}")
            String secretKey,

            @Value("${app.jwt.experation}") long expiration
    ) {
        this.secretKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secretKey));

        this.expiration = expiration;
    }



    public String generateToken(String username) {


        return Jwts.builder()

                .setSubject(username)

                .setIssuedAt(new Date())

                .setExpiration(new Date(System.currentTimeMillis() + expiration))

                .signWith(secretKey, SignatureAlgorithm.HS256)

                .compact();
    }



    public boolean validateToken(String token) {

        try {

            Jwts.parserBuilder()

                    .setSigningKey(secretKey)

                    .build()

                    .parseClaimsJws(token);

            return true;


        } catch (ExpiredJwtException e) {


            AUDIT.warn("JWT_EXPIRED user={}", e.getClaims().getSubject());

        } catch (SignatureException e) {

            AUDIT.warn("JWT_BAD_SIGNATURE");

        } catch (JwtException | IllegalArgumentException e) {

            AUDIT.warn("JWT_INVALID type={}", e.getClass().getSimpleName());
        }

        return false;

    }



    public String getUsernameFromToken(String token) {

        Claims claims = Jwts.parserBuilder()

                .setSigningKey(secretKey)

                .build()

                .parseClaimsJws(token)

                .getBody();

        return claims.getSubject();
    }
}
