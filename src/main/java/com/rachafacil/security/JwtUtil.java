package com.rachafacil.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtUtil {

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Value("${app.jwt.expiration-ms}")
    private long jwtExpirationMs;

    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * Gera token com subject no formato "email|TIPO"
     * O UserDetails.getUsername() já retorna nesse formato vindo do UserDetailsServiceImpl.
     */
    public String gerarToken(UserDetails userDetails) {
        return Jwts.builder()
                .subject(userDetails.getUsername()) // ex: "joao@email.com|USUARIO"
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + jwtExpirationMs))
                .signWith(getSigningKey())
                .compact();
    }

    /**
     * Extrai o subject completo do token (formato "email|TIPO").
     * Use extrairEmail() ou extrairTipo() se precisar de cada parte separada.
     */
    public String extrairUsername(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    /** Extrai apenas o e-mail do token. */
    public String extrairEmail(String token) {
        String subject = extrairUsername(token);
        return subject.split("\\|")[0];
    }

    /** Extrai apenas o tipo (USUARIO ou PROPRIETARIO) do token. */
    public String extrairTipo(String token) {
        String subject = extrairUsername(token);
        String[] partes = subject.split("\\|");
        return partes.length > 1 ? partes[1] : "";
    }

    /**
     * Valida o token comparando o subject completo (email|TIPO)
     * com o username do UserDetails.
     */
    public boolean validarToken(String token, UserDetails userDetails) {
        try {
            String username = extrairUsername(token);
            return username.equals(userDetails.getUsername()) && !isTokenExpirado(token);
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    private boolean isTokenExpirado(String token) {
        Date expiracao = Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getExpiration();
        return expiracao.before(new Date());
    }
}
