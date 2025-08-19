package com.darwinruiz.shoplite.repositories;

import com.darwinruiz.shoplite.databaseshoplite.connexiondb;
import com.darwinruiz.shoplite.models.Product;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProductRepository {

    public List<Product> findAll() {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT id, name, price FROM products WHERE active = true ORDER BY name";
        
        try (Connection conn = connexiondb.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Product product = new Product(
                    rs.getLong("id"),
                    rs.getString("name"),
                    rs.getDouble("price")
                );
                products.add(product);
            }
            
        } catch (SQLException e) {
            System.err.println("Error al obtener todos los productos: " + e.getMessage());
        }
        
        return products;
    }

    public Optional<Product> findById(long id) {
        String sql = "SELECT id, name, price FROM products WHERE id = ? AND active = true";
        
        try (Connection conn = connexiondb.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                Product product = new Product(
                    rs.getLong("id"),
                    rs.getString("name"),
                    rs.getDouble("price")
                );
                return Optional.of(product);
            }
            
        } catch (SQLException e) {
            System.err.println("Error al buscar producto por ID: " + e.getMessage());
        }
        
        return Optional.empty();
    }

    public boolean save(Product product) {
        String sql = "INSERT INTO products (name, price, description, stock, category, image_url, active) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = connexiondb.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, product.getName());
            stmt.setDouble(2, product.getPrice());
            stmt.setString(3, product.getDescription() != null ? product.getDescription() : "Descripción del producto");
            stmt.setInt(4, product.getStock());
            stmt.setString(5, product.getCategory() != null ? product.getCategory() : "General");
            stmt.setString(6, product.getImageUrl() != null ? product.getImageUrl() : "https://via.placeholder.com/300x200?text=Producto");
            stmt.setBoolean(7, product.isActive());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                // Obtener el ID generado y asignarlo al producto
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    product.setId(generatedKeys.getLong(1));
                }
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("Error al guardar producto: " + e.getMessage());
        }
        
        return false;
    }

    public boolean update(Product product) {
        String sql = "UPDATE products SET name = ?, price = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        
        try (Connection conn = connexiondb.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, product.getName());
            stmt.setDouble(2, product.getPrice());
            stmt.setLong(3, product.getId());
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error al actualizar producto: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteById(long id) {
        // Soft delete - marcar como inactivo en lugar de eliminar
        String sql = "UPDATE products SET active = false, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        
        try (Connection conn = connexiondb.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error al eliminar producto: " + e.getMessage());
            return false;
        }
    }

    public List<Product> findByCategory(String category) {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT id, name, price FROM products WHERE category = ? AND active = true ORDER BY name";
        
        try (Connection conn = connexiondb.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, category);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Product product = new Product(
                    rs.getLong("id"),
                    rs.getString("name"),
                    rs.getDouble("price")
                );
                products.add(product);
            }
            
        } catch (SQLException e) {
            System.err.println("Error al buscar productos por categoría: " + e.getMessage());
        }
        
        return products;
    }

    public List<Product> findByPriceRange(double minPrice, double maxPrice) {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT id, name, price FROM products WHERE price BETWEEN ? AND ? AND active = true ORDER BY price";
        
        try (Connection conn = connexiondb.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setDouble(1, minPrice);
            stmt.setDouble(2, maxPrice);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Product product = new Product(
                    rs.getLong("id"),
                    rs.getString("name"),
                    rs.getDouble("price")
                );
                products.add(product);
            }
            
        } catch (SQLException e) {
            System.err.println("Error al buscar productos por rango de precio: " + e.getMessage());
        }
        
        return products;
    }

    public List<Product> searchByName(String searchTerm) {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT id, name, price FROM products WHERE LOWER(name) LIKE LOWER(?) AND active = true ORDER BY name";
        
        try (Connection conn = connexiondb.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, "%" + searchTerm + "%");
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Product product = new Product(
                    rs.getLong("id"),
                    rs.getString("name"),
                    rs.getDouble("price")
                );
                products.add(product);
            }
            
        } catch (SQLException e) {
            System.err.println("Error al buscar productos por nombre: " + e.getMessage());
        }
        
        return products;
    }

    // Método para obtener el siguiente ID (aunque ahora se maneja automáticamente)
    public long getNextId() {
        String sql = "SELECT COALESCE(MAX(id), 0) + 1 FROM products";
        
        try (Connection conn = connexiondb.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getLong(1);
            }
            
        } catch (SQLException e) {
            System.err.println("Error al obtener siguiente ID: " + e.getMessage());
        }
        
        return 1L;
    }
}