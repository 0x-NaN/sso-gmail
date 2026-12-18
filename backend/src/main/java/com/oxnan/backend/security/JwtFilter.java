package com.oxnan.backend.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtFilter extends OncePerRequestFilter
{
    private final JwtSvc Jwt;

    public JwtFilter(JwtSvc Jwt)
    {
        this.Jwt=Jwt;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest req,
            HttpServletResponse res,
            FilterChain Chain) throws ServletException, IOException
    {
        String AuthHdr=req.getHeader("Authorization");

        if (AuthHdr !=null && AuthHdr.startsWith("Bearer "))
        {
            String Token=AuthHdr.substring(7);

            if (Jwt.IsValid(Token))
            {
                Claims Body=Jwt.ReadToken(Token);
                String Email=Body.getSubject();

                String RoleName=Body.get("role", String.class);
                List<SimpleGrantedAuthority> Auths=(RoleName !=null)
                        ? List.of(new SimpleGrantedAuthority("ROLE_" + RoleName))
                        : List.of();

                UsernamePasswordAuthenticationToken AuthToken=new UsernamePasswordAuthenticationToken(Email, null, Auths);
                SecurityContextHolder.getContext().setAuthentication(AuthToken);
            }
        }
        Chain.doFilter(req, res);
    }
}
