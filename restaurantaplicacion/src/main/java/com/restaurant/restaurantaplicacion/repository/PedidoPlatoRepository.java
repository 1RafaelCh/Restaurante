package com.restaurant.restaurantaplicacion.repository;

import com.restaurant.restaurantaplicacion.model.PedidoPlato;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PedidoPlatoRepository
        extends JpaRepository<PedidoPlato, Long> {

    // =====================================
    // PLATOS MÁS VENDIDOS
    // =====================================

    @Query("""
        SELECT pp.plato.nombre, SUM(pp.cantidad)
        FROM PedidoPlato pp
        GROUP BY pp.plato.nombre
        ORDER BY SUM(pp.cantidad) DESC
    """)
    List<Object[]> obtenerPlatosMasVendidos();

    // =====================================
    // PLATOS MENOS VENDIDOS
    // =====================================

    @Query("""
        SELECT pp.plato.nombre, SUM(pp.cantidad)
        FROM PedidoPlato pp
        GROUP BY pp.plato.nombre
        ORDER BY SUM(pp.cantidad) ASC
    """)
    List<Object[]> obtenerPlatosMenosVendidos();

    // =====================================
    // PLATOS VENDIDOS POR MES
    // =====================================

    @Query(value = """
        SELECT
            pl.nombre,
            SUM(pp.cantidad)
        FROM pedido_platos pp
        INNER JOIN platos pl
            ON pp.plato_id = pl.id
        INNER JOIN pedidos p
            ON pp.pedido_id = p.id
        WHERE MONTH(p.fecha_hora) = :mes
        GROUP BY pl.nombre
        ORDER BY SUM(pp.cantidad) DESC
    """, nativeQuery = true)
    List<Object[]> obtenerPlatosPorMes(
            @Param("mes") Integer mes
    );

    // =====================================
    // TOTAL PLATOS VENDIDOS ESTE MES
    // =====================================

    @Query(value = """
        SELECT COALESCE(SUM(pp.cantidad),0)
        FROM pedido_platos pp
        INNER JOIN pedidos p
            ON pp.pedido_id = p.id
        WHERE MONTH(p.fecha_hora) = MONTH(CURDATE())
        AND YEAR(p.fecha_hora) = YEAR(CURDATE())
    """, nativeQuery = true)
    Long obtenerCantidadPlatosVendidosMes();

    // =====================================
    // PLATO QUE GENERA MÁS INGRESOS
    // =====================================

    @Query("""
        SELECT
            pp.plato.nombre,
            SUM(pp.cantidad * pp.precioUnitario)
        FROM PedidoPlato pp
        GROUP BY pp.plato.nombre
        ORDER BY SUM(pp.cantidad * pp.precioUnitario) DESC
    """)
    List<Object[]> obtenerPlatoMayorIngreso();

    // =====================================
    // TOP 5 PLATOS MÁS VENDIDOS
    // =====================================

    @Query("""
        SELECT
            pp.plato.nombre,
            SUM(pp.cantidad)
        FROM PedidoPlato pp
        GROUP BY pp.plato.nombre
        ORDER BY SUM(pp.cantidad) DESC
    """)
    List<Object[]> obtenerTop5Platos();

@Query(value = """
SELECT COALESCE(SUM(pp.cantidad),0)
FROM pedido_platos pp
INNER JOIN pedidos p
ON p.id = pp.pedido_id
WHERE MONTH(p.fecha_hora) = :mes
""", nativeQuery = true)
Long obtenerCantidadPlatosVendidosPorMes(
        @Param("mes") Integer mes
);
}