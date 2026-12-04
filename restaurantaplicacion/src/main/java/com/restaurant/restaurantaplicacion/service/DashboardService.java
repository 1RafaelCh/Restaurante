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

public Double obtenerVentasPorMesValor(
        Integer mes
) {

    Double total =
            pedidoRepository
                    .obtenerVentasPorMes(mes);

    if(total == null) {

        return 0.0;

    }

    return total;
}    
    
public String obtenerVentasPorMes(
        Integer mes,
        String nombreMes
) {

    Double total =
            pedidoRepository
                    .obtenerVentasPorMes(mes);

    if(total == null) {
        total = 0.0;
    }

    return "💰 Ventas de "
            + nombreMes
            + ": S/ "
            + String.format("%.2f", total);
}
public String obtenerReporteEjecutivo(
        Integer mes,
        String nombreMes
) {

    Double ventas =
            pedidoRepository
                    .obtenerVentasPorMes(mes);

    if (ventas == null) {

        ventas = 0.0;

    }

    Long cantidadPlatos =
            pedidoPlatoRepository
                    .obtenerCantidadPlatosVendidosPorMes(mes);

    List<Object[]> platosTop =
            pedidoPlatoRepository
                    .obtenerPlatosPorMes(mes);

    String platoTop =
            "Sin información";

    Long cantidadTop =
            0L;

    if (!platosTop.isEmpty()) {

        platoTop =
                platosTop.get(0)[0].toString();

        cantidadTop =
                ((Number) platosTop.get(0)[1]).longValue();

    }

    List<Object[]> menosVendidos =
            pedidoPlatoRepository
                    .obtenerPlatosMenosVendidos();

    String platoPromocionar =
            "Sin información";

    if (!menosVendidos.isEmpty()) {

        platoPromocionar =
                menosVendidos.get(0)[0].toString();

    }

    return """
<b>📋 REPORTE EJECUTIVO - %s</b><br><br>

💰 <b>Ventas Totales</b><br>
S/ %.2f<br><br>

📦 <b>Total de Platos Vendidos</b><br>
%d unidades<br><br>

🏆 <b>Producto Líder</b><br>
%s (%d ventas)<br><br>

📈 <b>Producto a Promocionar</b><br>
%s<br><br>

🧠 <b>Conclusión Gerencial</b><br>
El restaurante presenta actividad comercial durante %s.
Se recomienda mantener la promoción de los productos líderes y reforzar campañas para productos de baja rotación.
"""
.formatted(
        nombreMes.toUpperCase(),
        ventas,
        cantidadPlatos,
        platoTop,
        cantidadTop,
        platoPromocionar,
        nombreMes
);

}
public String obtenerDiagnosticoMes(
        Integer mes,
        String nombreMes
) {

    Double ventas =
            pedidoRepository
                    .obtenerVentasPorMes(mes);

    if (ventas == null) {

        ventas = 0.0;

    }

    Long cantidadPlatos =
            pedidoPlatoRepository
                    .obtenerCantidadPlatosVendidosPorMes(mes);

    List<Object[]> platosTop =
            pedidoPlatoRepository
                    .obtenerPlatosPorMes(mes);

    String productoTop =
            "Sin información";

    if (!platosTop.isEmpty()) {

        productoTop =
                platosTop.get(0)[0].toString();

    }

    List<Object[]> menosVendidos =
            pedidoPlatoRepository
                    .obtenerPlatosMenosVendidos();

    String productoLento =
            "Sin información";

    if (!menosVendidos.isEmpty()) {

        productoLento =
                menosVendidos.get(0)[0].toString();

    }

    return """
<b>📊 DIAGNÓSTICO DEL MES - %s</b><br><br>

✅ Ventas registradas:<br>
S/ %.2f<br><br>

🏆 Producto estrella:<br>
%s<br><br>

⚠ Producto de baja rotación:<br>
%s<br><br>

📦 Platos vendidos:<br>
%d unidades<br><br>

📈 Conclusión:<br>
El mes presentó actividad comercial positiva. Se recomienda fortalecer la promoción de productos con menor rotación.
"""
.formatted(
        nombreMes.toUpperCase(),
        ventas,
        productoTop,
        productoLento,
        cantidadPlatos
);

}

// =====================================
// DECISIONES RECOMENDADAS
// =====================================

public String obtenerDecisionesRecomendadas() {

    List<Object[]> menosVendidos =
            pedidoPlatoRepository
                    .obtenerPlatosMenosVendidos();

    String productoPromocionar =
            "Sin información";

    if (!menosVendidos.isEmpty()) {

        productoPromocionar =
                menosVendidos.get(0)[0].toString();

    }

    List<ClienteFrecuenteDTO> clientes =
            obtenerClientesFrecuentes();

    String clienteTop =
            "Sin información";

    if (!clientes.isEmpty()) {

        clienteTop =
                clientes.get(0).getNombreCliente();

    }

    return """
<b>🧠 DECISIONES RECOMENDADAS</b><br><br>

📈 Acción Comercial<br>
Promocionar el producto %s debido a su baja rotación.<br><br>

👥 Fidelización<br>
Diseñar beneficios para clientes frecuentes como %s.<br><br>

🍽 Productos<br>
Potenciar la visibilidad de productos con menor demanda.<br><br>

📊 Gestión Comercial<br>
Monitorear mensualmente los productos más vendidos y menos vendidos para ajustar promociones y campañas.
"""
.formatted(
        productoPromocionar,
        clienteTop
);

}
// =====================================
// MEJOR CLIENTE POR MES
// =====================================

public String obtenerMejorClientePorMes(
        Integer mes,
        String nombreMes
) {

    List<Object[]> resultado =
            pedidoRepository
                    .obtenerMejorClientePorMes(mes);

    if(resultado.isEmpty()) {

        return "No existen clientes registrados para "
                + nombreMes + ".";

    }

    String cliente =
            resultado.get(0)[0].toString();

    Long pedidos =
            ((Number) resultado.get(0)[1]).longValue();

    return """
<b>👤 CLIENTE DESTACADO - %s</b><br><br>

⭐ Cliente:<br>
%s<br><br>

📦 Pedidos realizados:<br>
%d<br><br>

🎁 Recomendación:<br>
Considerar beneficios de fidelización para este cliente.
"""
.formatted(
            nombreMes.toUpperCase(),
            cliente,
            pedidos
    );

}
// =====================================
// MEJOR MES
// =====================================

public String obtenerMejorMes() {

    List<Object[]> resultado =
            pedidoRepository
                    .obtenerMejorMes();

    if(resultado.isEmpty()) {

        return "No existen ventas registradas.";

    }

    Integer mes =
            ((Number) resultado.get(0)[0]).intValue();

    Double ventas =
            ((Number) resultado.get(0)[1]).doubleValue();

    String[] meses = {
            "",
            "Enero",
            "Febrero",
            "Marzo",
            "Abril",
            "Mayo",
            "Junio",
            "Julio",
            "Agosto",
            "Septiembre",
            "Octubre",
            "Noviembre",
            "Diciembre"
    };

    return """
<b>🏆 MEJOR MES DEL AÑO</b><br><br>

📅 Mes:<br>
%s<br><br>

💰 Ventas Registradas:<br>
S/ %.2f<br><br>

📈 Conclusión:<br>
Este fue el mes con mayor desempeño comercial registrado.
"""
.formatted(
            meses[mes],
            ventas
    );

}
// =====================================
// PEOR MES
// =====================================

public String obtenerPeorMes() {

    List<Object[]> resultado =
            pedidoRepository
                    .obtenerPeorMes();

    if(resultado.isEmpty()) {

        return "No existen ventas registradas.";

    }

    Integer mes =
            ((Number) resultado.get(0)[0]).intValue();

    Double ventas =
            ((Number) resultado.get(0)[1]).doubleValue();

    String[] meses = {
            "",
            "Enero",
            "Febrero",
            "Marzo",
            "Abril",
            "Mayo",
            "Junio",
            "Julio",
            "Agosto",
            "Septiembre",
            "Octubre",
            "Noviembre",
            "Diciembre"
    };

    return """
<b>⚠ MES CON MENOR RENDIMIENTO</b><br><br>

📅 Mes:<br>
%s<br><br>

💰 Ventas Registradas:<br>
S/ %.2f<br><br>

📉 Conclusión:<br>
Este fue el mes con menor volumen de ventas registrado. Se recomienda analizar campañas, promociones y comportamiento de demanda para mejorar el rendimiento.
"""
.formatted(
            meses[mes],
            ventas
    );

}
public String obtenerComparacionMeses(
        Integer mes1,
        String nombreMes1,
        Integer mes2,
        String nombreMes2
) {

    Double ventasMes1 =
            pedidoRepository
                    .obtenerVentasPorMes(mes1);

    Double ventasMes2 =
            pedidoRepository
                    .obtenerVentasPorMes(mes2);

    if (ventasMes1 == null) {

        ventasMes1 = 0.0;

    }

    if (ventasMes2 == null) {

        ventasMes2 = 0.0;

    }

    Double diferencia =
            ventasMes2 - ventasMes1;

    String mejorMes =
            ventasMes1 > ventasMes2
                    ? nombreMes1
                    : nombreMes2;

    Double porcentaje = 0.0;

    if (ventasMes1 > 0) {

        porcentaje =
                (diferencia / ventasMes1) * 100;

    }

    return """
<b>📊 COMPARACIÓN DE MESES</b><br><br>

📅 %s<br>
💰 Ventas: S/ %.2f<br><br>

📅 %s<br>
💰 Ventas: S/ %.2f<br><br>

📈 Diferencia:<br>
S/ %.2f<br><br>

🏆 Mejor desempeño:<br>
%s<br><br>

📊 Variación:<br>
%.2f%%
"""
.formatted(
        nombreMes1.toUpperCase(),
        ventasMes1,
        nombreMes2.toUpperCase(),
        ventasMes2,
        Math.abs(diferencia),
        mejorMes.toUpperCase(),
        Math.abs(porcentaje)
);

}
public String obtenerEvolucionVentas() {

    List<Object[]> ventas =
            pedidoRepository
                    .obtenerVentasPorTodosLosMeses();

    if (ventas.isEmpty()) {

        return "No existen ventas registradas.";

    }

    String[] meses = {
            "",
            "Enero",
            "Febrero",
            "Marzo",
            "Abril",
            "Mayo",
            "Junio",
            "Julio",
            "Agosto",
            "Septiembre",
            "Octubre",
            "Noviembre",
            "Diciembre"
    };

    StringBuilder respuesta =
            new StringBuilder();

    respuesta.append("<b>📈 EVOLUCIÓN DE VENTAS</b><br><br>");

    Double mayorVenta = 0.0;
    String mejorMes = "";

    Double menorVenta = Double.MAX_VALUE;
    String peorMes = "";

    for (Object[] fila : ventas) {

        Integer mes =
                ((Number) fila[0]).intValue();

        Double total =
                ((Number) fila[1]).doubleValue();

        respuesta.append("📅 ")
                .append(meses[mes])
                .append(": S/ ")
                .append(String.format("%.2f", total))
                .append("<br>");

        if (total > mayorVenta) {

            mayorVenta = total;
            mejorMes = meses[mes];

        }

        if (total < menorVenta) {

            menorVenta = total;
            peorMes = meses[mes];

        }
    }

    respuesta.append("<br>")
            .append("🏆 Mejor mes: ")
            .append(mejorMes)
            .append("<br><br>")
            .append("⚠ Peor mes: ")
            .append(peorMes);

    return respuesta.toString();
}
public String obtenerAlertasNegocio() {

    List<Object[]> ventas =
            pedidoRepository
                    .obtenerVentasPorTodosLosMeses();

    if (ventas.isEmpty()) {

        return "No existen datos suficientes para generar alertas.";

    }

    Double menorVenta = Double.MAX_VALUE;
    String peorMes = "";

    String[] meses = {
            "",
            "Enero",
            "Febrero",
            "Marzo",
            "Abril",
            "Mayo",
            "Junio",
            "Julio",
            "Agosto",
            "Septiembre",
            "Octubre",
            "Noviembre",
            "Diciembre"
    };

    for (Object[] fila : ventas) {

        Integer mes =
                ((Number) fila[0]).intValue();

        Double total =
                ((Number) fila[1]).doubleValue();

        if (total < menorVenta) {

            menorVenta = total;
            peorMes = meses[mes];

        }
    }

    String productoMenosVendido =
            obtenerProductoMenosVendido()
                    .replace("⚠ Producto menos vendido: ", "");

    return """
<b>⚠ ALERTAS DEL NEGOCIO</b><br><br>

📉 Mes con menor rendimiento:<br>
%s<br><br>

🍽 Producto con baja rotación:<br>
%s<br><br>

🧠 Riesgo Detectado:<br>
Existen productos con baja demanda que podrían afectar la rentabilidad si no se gestionan adecuadamente.<br><br>

✅ Recomendación:<br>
Incrementar promociones, revisar precios y potenciar campañas para productos de menor rotación.
"""
.formatted(
            peorMes,
            productoMenosVendido
    );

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
                .append("</b><br><br>");

        for (Object[] plato : platos) {

            respuesta.append("• ")
                    .append(plato[0])
                    .append(": ")
                    .append(plato[1])
                    .append(" unidades")
                    .append("<br>");
        }
        


        
        return respuesta.toString();
    }


}