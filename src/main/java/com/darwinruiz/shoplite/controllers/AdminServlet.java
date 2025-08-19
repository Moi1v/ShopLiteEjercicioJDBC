package com.darwinruiz.shoplite.controllers;

import com.darwinruiz.shoplite.models.Product;
import com.darwinruiz.shoplite.repositories.ProductRepository;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Requisito (POST): validar y crear un nuevo producto en PostgreSQL y redirigir a /home.
 */
@WebServlet("/admin")
public class AdminServlet extends HttpServlet {
    private final ProductRepository repo = new ProductRepository();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            req.getRequestDispatcher("/admin.jsp").forward(req, resp);
        } catch (Exception e) {
            throw new IOException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // Leer parámetros del formulario
        String name = req.getParameter("name");
        String priceStr = req.getParameter("price");
        String description = req.getParameter("description");
        String stockStr = req.getParameter("stock");
        String category = req.getParameter("category");
        String imageUrl = req.getParameter("image_url");
        
        // Validar nombre no vacío
        if (name == null || name.trim().isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/admin?err=1");
            return;
        }
        
        // Validar y convertir precio
        double price;
        try {
            price = Double.parseDouble(priceStr);
            if (price <= 0) {
                resp.sendRedirect(req.getContextPath() + "/admin?err=1");
                return;
            }
        } catch (NumberFormatException e) {
            resp.sendRedirect(req.getContextPath() + "/admin?err=1");
            return;
        }
        
        // Validar y convertir stock
        int stock = 0;
        if (stockStr != null && !stockStr.trim().isEmpty()) {
            try {
                stock = Integer.parseInt(stockStr);
                if (stock < 0) {
                    resp.sendRedirect(req.getContextPath() + "/admin?err=1");
                    return;
                }
            } catch (NumberFormatException e) {
                resp.sendRedirect(req.getContextPath() + "/admin?err=1");
                return;
            }
        }
        
        // Asignar valores por defecto si están vacíos
        if (description == null || description.trim().isEmpty()) {
            description = "Descripción del producto";
        }
        if (category == null || category.trim().isEmpty()) {
            category = "General";
        }
        if (imageUrl == null || imageUrl.trim().isEmpty()) {
            imageUrl = "https://via.placeholder.com/300x200?text=Producto";
        }
        
        // Crear nuevo producto con todos los parámetros
        Product newProduct = new Product(
            name.trim(), 
            price, 
            description.trim(), 
            stock, 
            category.trim(), 
            imageUrl.trim()
        );
        
        // Guardar en la base de datos
        boolean saved = repo.save(newProduct);
        
        if (saved) {
            // Redirigir a /home si se guardó exitosamente
            resp.sendRedirect(req.getContextPath() + "/home");
        } else {
            // Redirigir a /admin con error si falló el guardado
            resp.sendRedirect(req.getContextPath() + "/admin?err=1");
        }
    }
}