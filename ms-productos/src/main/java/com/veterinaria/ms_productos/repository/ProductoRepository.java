package com.veterinaria.ms_productos.repository;

import com.veterinaria.ms_productos.model.Producto;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, String> {
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Producto p SET p.stock = p.stock - :cantidad WHERE p.codigo = :codigo AND p.stock >= :cantidad")
    int descontarStockDisponible(@Param("codigo") String codigo, @Param("cantidad") int cantidad);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Producto p SET p.stock = p.stock + :cantidad WHERE p.codigo = :codigo")
    int reponerStock(@Param("codigo") String codigo, @Param("cantidad") int cantidad);
}