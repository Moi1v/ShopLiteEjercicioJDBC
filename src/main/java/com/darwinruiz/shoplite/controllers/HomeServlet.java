package com.darwinruiz.shoplite.controllers;

import com.darwinruiz.shoplite.models.Product;
import com.darwinruiz.shoplite.repositories.ProductRepository;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet("/home")
public class HomeServlet extends HttpServlet {
    private final ProductRepository repo = new ProductRepository();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // Obtener todos los productos de la base de datos
        List<Product> allProducts = repo.findAll();
        
        // Parámetros de paginación con valores por defecto
        int page = 1;
        int size = 6; // 6 productos por página
        
        // Leer parámetros de query
        String pageParam = req.getParameter("page");
        String sizeParam = req.getParameter("size");
        
        try {
            if (pageParam != null && !pageParam.isEmpty()) {
                page = Math.max(1, Integer.parseInt(pageParam));
            }
            if (sizeParam != null && !sizeParam.isEmpty()) {
                size = Math.max(1, Math.min(20, Integer.parseInt(sizeParam))); // máximo 20 por página
            }
        } catch (NumberFormatException e) {
            // Usar valores por defecto si hay error en parsing
            page = 1;
            size = 6;
        }
        
        // Calcular paginación
        int total = allProducts.size();
        int totalPages = (int) Math.ceil((double) total / size);
        int startIndex = (page - 1) * size;
        int endIndex = Math.min(startIndex + size, total);
        
        // Obtener sublista para la página actual
        List<Product> pageItems = allProducts.subList(startIndex, endIndex);
        
        // Enviar datos a la JSP
        req.setAttribute("items", pageItems);
        req.setAttribute("page", page);
        req.setAttribute("size", size);
        req.setAttribute("total", total);
        req.setAttribute("totalPages", totalPages);
        req.setAttribute("hasNext", page < totalPages);
        req.setAttribute("hasPrevious", page > 1);

        try {
            req.getRequestDispatcher("/home.jsp").forward(req, resp);
        } catch (Exception e) {
            throw new IOException(e);
        }
    }
}
