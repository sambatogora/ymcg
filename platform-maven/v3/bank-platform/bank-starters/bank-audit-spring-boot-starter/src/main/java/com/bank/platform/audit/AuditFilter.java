package com.bank.platform.audit;

import java.io.IOException;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Trace chaque requête HTTP (méthode, URI, statut, durée) avec un identifiant de corrélation.
 * L'identifiant reçu dans l'en-tête est réutilisé, sinon un nouveau est généré, puis renvoyé au client.
 */
public class AuditFilter extends OncePerRequestFilter {

    private static final Logger AUDIT = LoggerFactory.getLogger("bank.audit");

    private final String correlationHeader;

    public AuditFilter(String correlationHeader) {
        this.correlationHeader = correlationHeader;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String recu = request.getHeader(correlationHeader);
        String correlationId = (recu == null || recu.isBlank()) ? UUID.randomUUID().toString() : recu;
        response.setHeader(correlationHeader, correlationId);

        long debut = System.nanoTime();
        try {
            chain.doFilter(request, response);
        } finally {
            long dureeMs = (System.nanoTime() - debut) / 1_000_000;
            AUDIT.info("AUDIT correlationId={} method={} uri={} status={} durationMs={}",
                    correlationId, request.getMethod(), request.getRequestURI(), response.getStatus(), dureeMs);
        }
    }
}
