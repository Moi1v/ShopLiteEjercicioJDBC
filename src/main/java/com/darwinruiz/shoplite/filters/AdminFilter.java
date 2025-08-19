package com.darwinruiz.shoplite.filters;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Requisito: permitir /admin solo a usuarios con rol "ADMIN"; los demás ven 403.jsp.
 */
public class AdminFilter implements Filter {
    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest r = (HttpServletRequest) req;
        HttpServletResponse p = (HttpServletResponse) res;

        // Requisito: validar sesión existente y atributo "role" con valor "ADMIN".
        HttpSession session = r.getSession(false);
        if (session == null || session.getAttribute("role") == null || 
            !"ADMIN".equals(session.getAttribute("role"))) {
            // Si no cumple, hacer forward a /403.jsp
            r.getRequestDispatcher("/403.jsp").forward(req, res);
            return;
        }

        // Si cumple, continuar
        chain.doFilter(req, res);
    }
}
