package com.restaurant.restaurantaplicacion.service;

import com.restaurant.restaurantaplicacion.dto.ClienteFrecuenteDTO;
import com.restaurant.restaurantaplicacion.dto.DashboardResumenDTO;
import com.restaurant.restaurantaplicacion.dto.PlatoMasVendidoDTO;
import com.restaurant.restaurantaplicacion.dto.VentasPorDiaDTO;
import com.restaurant.restaurantaplicacion.repository.ClienteRepository;
import com.restaurant.restaurantaplicacion.repository.PedidoPlatoRepository;
import com.restaurant.restaurantaplicacion.repository.PedidoRepository;
import com.restaurant.restaurantaplicacion.repository.PlatoRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class DashboardService {

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private PlatoRepository platoRepository;

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private PedidoPlatoRepository pedidoPlatoRepository;

    // =====================================
    // RESUMEN GENERAL
    // =====================================

    public DashboardResumenDTO obtenerResumen() {

        DashboardResumenDTO dto =
                new DashboardResumenDTO();

        dto.setTotalClientes(
                clienteRepository.count()
        );

        dto.setTotalPlatos(
                platoRepository.count()
        );

        dto.setTotalPedidos(
                pedidoRepository.count()
        );

        dto.setVentasTotales(
                pedidoRepository.findAll()
                        .stream()
                        .mapToDouble(p -> p.getTotal())
                        .sum()
        );

        return dto;
    }

    // =====================================
    // TOP PLATOS
    // =====================================

    public List<PlatoMasVendidoDTO> obtenerTopPlatos() {

        return pedidoPlatoRepository
                .obtenerPlatosMasVendidos()
                .stream()
                .map(resultado ->
                        new PlatoMasVendidoDTO(
                                (String) resultado[0],
                                ((Number) resultado[1]).longValue()
                        )
                )
                .toList();
    }

    // =====================================
    // TOP 5 PLATOS
    // =====================================

    public String obtenerTop5PlatosTexto() {

        List<PlatoMasVendidoDTO> platos =
                obtenerTopPlatos();

        if (platos.isEmpty()) {
            return "No existen ventas registradas.";
        }

        StringBuilder respuesta =
                new StringBuilder();

        respuesta.append("🏆 TOP 5 PLATOS MÁS VENDIDOS\n\n");

        for (int i = 0; i < Math.min(5, platos.size()); i++) {

            respuesta.append(i + 1)
                    .append(". ")
                    .append(platos.get(i).getNombrePlato())
                    .append(" - ")
                    .append(platos.get(i).getCantidadVendida())
                    .append(" ventas\n");
        }

        return respuesta.toString();
    }

    // =====================================
    // CLIENTES FRECUENTES
    // =====================================

    public List<ClienteFrecuenteDTO> obtenerClientesFrecuentes() {

        return pedidoRepository
                .obtenerClientesFrecuentes()
                .stream()
                .map(resultado ->
                        new ClienteFrecuenteDTO(
                                (String) resultado[0],
                                ((Number) resultado[1]).longValue()
                        )
                )
                .toList();
    }

    // =====================================
    // VENTAS POR DIA
    // =====================================

    public List<VentasPorDiaDTO> obtenerVentasPorDia() {

        return pedidoRepository
                .obtenerVentasPorDia()
                .stream()
                .map(resultado ->
                        new VentasPorDiaDTO(
                                resultado[0].toString(),
                                ((Number) resultado[1]).doubleValue()
                        )
                )
                .toList();
    }

    // =====================================
    // PLATO MAS VENDIDO
    // =====================================

    public String obtenerPlatoMasVendidoTexto() {

        List<PlatoMasVendidoDTO> platos =
                obtenerTopPlatos();

        if (platos.isEmpty()) {
            return "No existen ventas registradas.";
        }

        PlatoMasVendidoDTO plato =
                platos.get(0);

        return "El plato más vendido es "
                + plato.getNombrePlato()
                + " con "
                + plato.getCantidadVendida()
                + " ventas.";
    }

    // =====================================
    // CLIENTE MAS FRECUENTE
    // =====================================

    public String obtenerClienteFrecuenteTexto() {

        List<ClienteFrecuenteDTO> clientes =
                obtenerClientesFrecuentes();

        if (clientes.isEmpty()) {
            return "No existen clientes registrados.";
        }

        ClienteFrecuenteDTO cliente =
                clientes.get(0);

        return "El cliente más frecuente es "
                + cliente.getNombreCliente()
                + " con "
                + cliente.getCantidadPedidos()
                + " pedidos realizados.";
    }

    // =====================================
    // TOP CLIENTES
    // =====================================

    public String obtenerTopClientesTexto() {

        List<ClienteFrecuenteDTO> clientes =
                obtenerClientesFrecuentes();

        if (clientes.isEmpty()) {
            return "No existen clientes registrados.";
        }

        StringBuilder respuesta =
                new StringBuilder();

        respuesta.append("👥 CLIENTES FRECUENTES\n\n");

        clientes.stream()
                .limit(5)
                .forEach(c ->
                        respuesta.append("• ")
                                .append(c.getNombreCliente())
                                .append(" (")
                                .append(c.getCantidadPedidos())
                                .append(" pedidos)\n")
                );

        return respuesta.toString();
    }

    // =====================================
    // VENTAS TOTALES
    // =====================================

    public String obtenerVentasTotalesTexto() {

        DashboardResumenDTO resumen =
                obtenerResumen();

        return "Las ventas acumuladas son S/ "
                + String.format("%.2f",
                resumen.getVentasTotales());
    }

    // =====================================
    // PEDIDOS
    // =====================================

    public String obtenerPedidosTexto() {

        return "Actualmente existen "
                + obtenerResumen().getTotalPedidos()
                + " pedidos registrados.";
    }

    // =====================================
    // CLIENTES
    // =====================================

    public String obtenerTotalClientesTexto() {

        return "Actualmente existen "
                + obtenerResumen().getTotalClientes()
                + " clientes registrados.";
    }

    // =====================================
    // PLATOS
    // =====================================

    public String obtenerTotalPlatosTexto() {

        return "Actualmente existen "
                + obtenerResumen().getTotalPlatos()
                + " platos registrados.";
    }

   // =====================================
// PLATOS VENDIDOS ESTE MES
// =====================================

public String obtenerPlatosVendidosMesTexto() {

    Long total =
            pedidoPlatoRepository
                    .obtenerCantidadPlatosVendidosMes();

    return "Este mes se vendieron "
            + total
            + " platos.";
}

// =====================================
// CANTIDAD DE PLATOS POR MES
// =====================================

public String obtenerCantidadPlatosPorMes(
        Integer mes,
        String nombreMes
) {

    Long total =
            pedidoPlatoRepository
                    .obtenerCantidadPlatosVendidosPorMes(mes);

    if (total == null) {
        total = 0L;
    }

    return "En "
            + nombreMes
            + " se vendieron "
            + total
            + " platos.";
}

    // =====================================
    // PRODUCTO MENOS VENDIDO
    // =====================================

    public String obtenerProductoMenosVendido() {

        List<Object[]> productos =
                pedidoPlatoRepository
                        .obtenerPlatosMenosVendidos();

        if (productos.isEmpty()) {
            return "No existe información registrada.";
        }

        String nombre =
                (String) productos.get(0)[0];

        Long cantidad =
                ((Number) productos.get(0)[1]).longValue();

        return "El producto con menor demanda es "
                + nombre
                + " con "
                + cantidad
                + " ventas registradas.";
    }

    // =====================================
    // PRODUCTO A PROMOCIONAR
    // =====================================

    public String obtenerRecomendacionPromocion() {

        List<Object[]> productos =
                pedidoPlatoRepository
                        .obtenerPlatosMenosVendidos();

        if (productos.isEmpty()) {
            return "No existe información suficiente.";
        }

        String nombre =
                (String) productos.get(0)[0];

        Long cantidad =
                ((Number) productos.get(0)[1]).longValue();

        return "Se recomienda promocionar "
                + nombre
                + " debido a que presenta únicamente "
                + cantidad
                + " ventas registradas.";
    }

    // =====================================
    // PLATO MAS RENTABLE
    // =====================================

    public String obtenerPlatoMayorIngresoTexto() {

        List<Object[]> resultado =
                pedidoPlatoRepository
                        .obtenerPlatoMayorIngreso();

        if (resultado.isEmpty()) {
            return "No existen ventas registradas.";
        }

        String nombre =
                (String) resultado.get(0)[0];

        Double ingreso =
                ((Number) resultado.get(0)[1]).doubleValue();

        return "El plato que genera más ingresos es "
                + nombre
                + " con S/ "
                + String.format("%.2f", ingreso);
    }

    // =====================================
    // MEJOR DIA VENTAS
    // =====================================

    public String obtenerMejorDiaVentas() {

        List<VentasPorDiaDTO> ventas =
                obtenerVentasPorDia();

        if (ventas.isEmpty()) {
            return "No existen ventas registradas.";
        }

        VentasPorDiaDTO mejor =
                ventas.stream()
                        .max((a, b) -> Double.compare(
                                a.getTotalVentas(),
                                b.getTotalVentas()
                        ))
                        .orElse(null);

        return "El día con mayores ventas fue "
                + mejor.getFecha()
                + " con un total de S/ "
                + mejor.getTotalVentas();
    }

    // =====================================
    // RESUMEN NEGOCIO
    // =====================================

    public String obtenerResumenNegocio() {

        DashboardResumenDTO resumen =
                obtenerResumen();

        List<PlatoMasVendidoDTO> platos =
                obtenerTopPlatos();

        List<ClienteFrecuenteDTO> clientes =
                obtenerClientesFrecuentes();

        String plato =
                platos.isEmpty()
                        ? "Sin información"
                        : platos.get(0).getNombrePlato();

        String cliente =
                clientes.isEmpty()
                        ? "Sin información"
                        : clientes.get(0).getNombreCliente();

        return """
                📊 RESUMEN DEL RESTAURANTE
                
                👥 Clientes registrados: %d
                🛒 Pedidos registrados: %d
                💰 Ventas acumuladas: S/ %.2f
                🍽 Plato más vendido: %s
                ⭐ Cliente frecuente: %s
                """
                .formatted(
                        resumen.getTotalClientes(),
                        resumen.getTotalPedidos(),
                        resumen.getVentasTotales(),
                        plato,
                        cliente
                );
    }

    // =====================================
    // RECOMENDACIONES
    // =====================================

    public String obtenerRecomendacionVentas() {

        return """
                📈 RECOMENDACIONES GERENCIALES
                
                • Promocionar los productos con menor rotación.
                • Fortalecer el programa de fidelización.
                • Ofrecer beneficios a los clientes frecuentes.
                • Aprovechar los días de mayor demanda para campañas especiales.
                """;
    }

    // =====================================
    // VENTAS POR FECHA
    // =====================================

    public String obtenerVentasPorFecha(
            LocalDate fecha
    ) {

        Double total =
                pedidoRepository
                        .obtenerVentasPorFecha(fecha);

        if (total == null) {
            total = 0.0;
        }

        return "Las ventas del "
                + fecha
                + " fueron S/ "
                + String.format("%.2f", total);
    }

    // =====================================
    // PLATOS POR MES
    // =====================================

    public String obtenerPlatosPorMes(
            Integer mes,
            String nombreMes
    ) {

        List<Object[]> platos =
                pedidoPlatoRepository
                        .obtenerPlatosPorMes(mes);

        if (platos.isEmpty()) {
            return "No existen ventas registradas para "
                    + nombreMes + ".";
        }

        StringBuilder respuesta =
                new StringBuilder();

        respuesta.append("🍽 REPORTE DE PLATOS - ")
                .append(nombreMes.toUpperCase())
                .append("\n\n");

        for (Object[] plato : platos) {

            respuesta.append("• ")
                    .append(plato[0])
                    .append(": ")
                    .append(plato[1])
                    .append(" unidades\n");
        }


        
        return respuesta.toString();
    }
}