package com.restaurant.restaurantaplicacion.repository;

import com.restaurant.restaurantaplicacion.model.EstadoPedido;
import com.restaurant.restaurantaplicacion.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    // Para Reportes (Ya existente)
    List<Pedido> findAllByFechaHoraBetween(LocalDateTime fechaInicio, LocalDateTime fechaFin);

    // --- CORRECCIÓN AQUÍ (Línea clave) ---
    // Antes: p.estado = 'PENDIENTE'
    // Ahora: p.estado IN ('PENDIENTE', 'POR_PAGAR')
    @Query("SELECT p.infoServicio, p.usuario.id, p.estado FROM Pedido p WHERE p.tipoServicio = 'LOCAL' AND p.estado IN ('PENDIENTE', 'POR_PAGAR')")
    List<Object[]> findMesasOcupadasConUsuario();
    // -------------------------------------

    // Este método busca por un estado específico, sirve para "Iniciar Pedido" (buscar si ya existe uno abierto)
    // Si quieres que el mesero pueda agregar platos a un pedido que ya envió a caja, 
    // tendrías que cambiar esto también, pero para visualizar mesas ocupadas, con la corrección de arriba basta.
    Optional<Pedido> findByInfoServicioAndEstadoAndTipoServicio(String infoServicio, EstadoPedido estado, String tipoServicio);

    // --- CONSULTA MAESTRA PARA BÚSQUEDA ---
    @Query("SELECT p FROM Pedido p " +
            "LEFT JOIN p.cliente c " +
            "LEFT JOIN p.empresa e " +
            "WHERE " +
            "(:fechaInicio IS NULL OR p.fechaHora >= :fechaInicio) AND " +
            "(:fechaFin IS NULL OR p.fechaHora <= :fechaFin) AND " +
            "(:clienteId IS NULL OR (c.id IS NOT NULL AND c.id = :clienteId)) AND " +
            "(:rucEmpresa IS NULL OR (e.ruc IS NOT NULL AND e.ruc = :rucEmpresa)) AND " +
            "(:infoServicio IS NULL OR p.infoServicio = :infoServicio)")
    List<Pedido> buscarPedidosConFiltros(
            @Param("fechaInicio") LocalDateTime fechaInicio,
            @Param("fechaFin") LocalDateTime fechaFin,
            @Param("clienteId") Long clienteId,
            @Param("rucEmpresa") String rucEmpresa,
            @Param("infoServicio") String infoServicio
    );
    
    @Query("""
    SELECT p.cliente.nombresApellidos, COUNT(p.id)
    FROM Pedido p
    WHERE p.cliente IS NOT NULL
    GROUP BY p.cliente.nombresApellidos
    ORDER BY COUNT(p.id) DESC
    """)
    List<Object[]> obtenerClientesFrecuentes();


        @Query(value = """
    SELECT 
    DATE(fecha_hora) as fecha,
    SUM(total) as totalVentas
    FROM pedidos
    GROUP BY DATE(fecha_hora)
    ORDER BY DATE(fecha_hora)
    """, nativeQuery = true)
    List<Object[]> obtenerVentasPorDia();

    @Query("""
        SELECT COALESCE(SUM(p.total),0)
        FROM Pedido p
        WHERE DATE(p.fechaHora) = :fecha
    """)
    Double obtenerVentasPorFecha(
            @Param("fecha") java.time.LocalDate fecha
);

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
    List<Object[]> obtenerPlatosPorMes(Integer mes);

@Query(value = """
    SELECT COALESCE(SUM(total),0)
    FROM pedidos
    WHERE MONTH(fecha_hora) = :mes
    """, nativeQuery = true)
    Double obtenerVentasPorMes(
            @Param("mes") Integer mes
    );

@Query(value = """
    SELECT
        c.nombres_apellidos,
        COUNT(p.id)
    FROM pedidos p
    INNER JOIN clientes c
        ON p.cliente_id = c.id
    WHERE MONTH(p.fecha_hora) = :mes
    GROUP BY c.nombres_apellidos
    ORDER BY COUNT(p.id) DESC
    LIMIT 1
    """, nativeQuery = true)
    List<Object[]> obtenerMejorClientePorMes(
            @Param("mes") Integer mes
    );

    @Query(value = """
        SELECT
            MONTH(fecha_hora) as mes,
            SUM(total) as ventas
        FROM pedidos
        GROUP BY MONTH(fecha_hora)
        ORDER BY ventas DESC
        LIMIT 1
        """, nativeQuery = true)
        List<Object[]> obtenerMejorMes();

@Query(value = """
        SELECT
            MONTH(fecha_hora) as mes,
            SUM(total) as ventas
        FROM pedidos
        GROUP BY MONTH(fecha_hora)
        ORDER BY ventas ASC
        LIMIT 1
        """, nativeQuery = true)
        List<Object[]> obtenerPeorMes();

        @Query(value = """
        SELECT
            MONTH(fecha_hora),
            SUM(total)
        FROM pedidos
        GROUP BY MONTH(fecha_hora)
        ORDER BY MONTH(fecha_hora)
        """, nativeQuery = true)
        List<Object[]> obtenerVentasPorTodosLosMeses();
}

