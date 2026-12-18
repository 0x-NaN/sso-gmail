package com.oxnan.backend.security;

import com.oxnan.backend.model.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtSvc
{
    private final SecretKey SignKey;
    private final long ExpMs;

    public JwtSvc(
            @Value("${app.jwt.secret}") String JwtSecret,
            @Value("${app.jwt.expiration-ms}") long ExpMs)
    {
        this.SignKey=Keys.hmacShaKeyFor(JwtSecret.getBytes(StandardCharsets.UTF_8));
        this.ExpMs=ExpMs;
    }

    public String MakeToken(String Email, Role UserRole)
    {
        Date Now=new Date();
        Date Exp=new Date(Now.getTime()+ExpMs);

        return Jwts.builder()
                .subject(Email)
                .claim("role", UserRole.name())
                .issuedAt(Now)
                .expiration(Exp)
                .signWith(SignKey)
                .compact();
    }

    public Claims ReadToken(String Token)
    {
        return Jwts.parser()
                .verifyWith(SignKey)
                .build()
                .parseSignedClaims(Token)
                .getPayload();
    }

    public boolean IsValid(String Token)
    {
        try
        {
            ReadToken(Token);
            return true;
        }
        catch (Exception Ex) {return false;}
    }
}