package com.example.employeemanagement.security;
import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.util.Date;
@Service
public class JwtService {
    @Value("${app.jwt.secret}") private String secret;
    @Value("${app.jwt.expiration-ms}") private long expirationMs;
    private SecretKey getSigningKey(){return Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));}
    public String generateToken(UserDetails user){
        Date now=new Date();
        return Jwts.builder().subject(user.getUsername()).issuedAt(now)
                .expiration(new Date(now.getTime()+expirationMs)).signWith(getSigningKey()).compact();
    }
    public String extractUsername(String token){return extractAllClaims(token).getSubject();}
    public boolean isTokenValid(String token,UserDetails user){
        return extractUsername(token).equals(user.getUsername()) && extractAllClaims(token).getExpiration().after(new Date());
    }
    public long getExpirationMs(){return expirationMs;}
    private Claims extractAllClaims(String token){
        return Jwts.parser().verifyWith(getSigningKey()).build().parseSignedClaims(token).getPayload();
    }
}
