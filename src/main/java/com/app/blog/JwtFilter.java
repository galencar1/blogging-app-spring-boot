package com.app.blog;

import com.app.blog.util.Constants;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.GenericFilterBean;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.Collections;

@Component
public class JwtFilter extends GenericFilterBean {
    @Override
    public void doFilter(ServletRequest sr, ServletResponse sr1, FilterChain fc) throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) sr;
        String header = httpRequest.getHeader("Authorization");
        System.out.println("[JWT FILTER] Authorization header: " + header);
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            try {
                Claims claims = Jwts.parser()
                        .setSigningKey(Constants.JWT_SECRET)
                        .parseClaimsJws(token)
                        .getBody();
                String email = (String) claims.get("email");
                System.out.println("[JWT FILTER] Token válido. Email extraído: " + email);
                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                        email, null, Collections.singletonList(() -> "ROLE_USER"));
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(httpRequest));
                SecurityContextHolder.getContext().setAuthentication(authentication);
                System.out.println("[JWT FILTER] SecurityContextHolder autenticado para: " + email);
            } catch (Exception e) {
                System.out.println("[JWT FILTER] Token inválido: " + e.getMessage());
                ((javax.servlet.http.HttpServletResponse) sr1).setStatus(javax.servlet.http.HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                sr1.getWriter().write("Unable to read JSON value");
                sr1.getWriter().flush();
                return;
            }
        } else {
            System.out.println("[JWT FILTER] Authorization header ausente ou mal formatado.");
        }
        System.out.println("[JWT FILTER] Chamando chain.doFilter...");
        fc.doFilter(sr, sr1);
        System.out.println("[JWT FILTER] chain.doFilter retornou.");
    }
}
