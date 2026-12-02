package com.restaurant.restaurantaplicacion.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.Normalizer;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class AsistenteService {

    @Autowired
    private DashboardService dashboardService;

    public String responderPregunta(String pregunta) {

        pregunta = Normalizer
                .normalize(pregunta, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase()
                .trim();

        Pattern patronFecha =
                Pattern.compile("\\d{2}/\\d{2}/\\d{4}");

        Matcher matcher =
                patronFecha.matcher(pregunta);

        // ============================
        // VENTAS POR FECHA
        // ============================

        if (matcher.find()) {

            if (
                    pregunta.contains("ventas")
                            || pregunta.contains("vendio")
                            || pregunta.contains("se vendio")
                            || pregunta.contains("vendido")
            ) {

                try {

                    String fechaTexto =
                            matcher.group();

                    LocalDate fecha =
                            LocalDate.parse(
                                    fechaTexto,
                                    DateTimeFormatter.ofPattern("dd/MM/yyyy")
                            );

                    return dashboardService
                            .obtenerVentasPorFecha(fecha);

                } catch (Exception e) {

                    return "No pude interpretar la fecha indicada.";
                }
            }
        }

        // ============================
        // TOP 5 PLATOS MÁS VENDIDOS
        // ============================

        if (
                pregunta.contains("top 5")
                        || pregunta.contains("5 platos")
                        || pregunta.contains("cinco platos")
                        || pregunta.contains("platos mas vendidos")
        ) {

            return dashboardService
                    .obtenerTop5PlatosTexto();
        }

        // ============================
        // MESES
        // ============================

        String[] meses = {
                "enero",
                "febrero",
                "marzo",
                "abril",
                "mayo",
                "junio",
                "julio",
                "agosto",
                "septiembre",
                "octubre",
                "noviembre",
                "diciembre"
        };

        // ============================
        // ¿CUÁNTOS PLATOS SE VENDIERON?
        // ============================

        for (int i = 0; i < meses.length; i++) {

            if (
                    pregunta.contains(meses[i])
                            && pregunta.contains("cuantos")
                            && pregunta.contains("platos")
            ) {

                return dashboardService
                        .obtenerCantidadPlatosPorMes(
                                i + 1,
                                meses[i]
                        );
            }
        }

        // ============================
        // ¿QUÉ PLATOS SE VENDIERON?
        // ============================

        for (int i = 0; i < meses.length; i++) {

            if (
                    pregunta.contains(meses[i])
                            &&
                            (
                                    pregunta.startsWith("que platos")
                                            || pregunta.startsWith("cuales son los platos")
                                            || pregunta.contains("que platos se vendieron")
                                            || pregunta.contains("platos consumidos")
                            )
            ) {

                return dashboardService
                        .obtenerPlatosPorMes(
                                i + 1,
                                meses[i]
                        );
            }
        }

        // ============================
        // PLATOS VENDIDOS ESTE MES
        // ============================

        if (
                pregunta.contains("vendieron este mes")
                        || pregunta.contains("platos vendidos este mes")
        ) {

            return dashboardService
                    .obtenerPlatosVendidosMesTexto();
        }

        // ============================
        // PLATO MÁS RENTABLE
        // ============================

        if (
                pregunta.contains("plato genera mas ingresos")
                        || pregunta.contains("producto genera mas ingresos")
                        || pregunta.contains("plato mas rentable")
        ) {

            return dashboardService
                    .obtenerPlatoMayorIngresoTexto();
        }

        // ============================
        // RESUMEN DEL NEGOCIO
        // ============================

        if (
                pregunta.contains("resumen")
                        || pregunta.contains("como va el negocio")
                        || pregunta.contains("estado del negocio")
                        || pregunta.contains("resumen del restaurante")
        ) {

            return dashboardService
                    .obtenerResumenNegocio();
        }

        // ============================
        // RECOMENDACIONES GERENCIALES
        // ============================

        if (
                pregunta.contains("aumentar ventas")
                        || pregunta.contains("estrategia")
                        || pregunta.contains("recomiendas")
                        || pregunta.contains("mejorar ventas")
        ) {

            return dashboardService
                    .obtenerRecomendacionVentas();
        }

        // ============================
        // MEJOR DÍA DE VENTAS
        // ============================

        if (
                pregunta.contains("mejor dia")
                        || pregunta.contains("mayores ventas")
                        || pregunta.contains("dia vende mas")
                        || pregunta.contains("dia con mas ventas")
        ) {

            return dashboardService
                    .obtenerMejorDiaVentas();
        }

        // ============================
        // PRODUCTO MENOS VENDIDO
        // ============================

        if (
                pregunta.contains("menos vendido")
                        || pregunta.contains("menor demanda")
                        || pregunta.contains("producto menos vendido")
        ) {

            return dashboardService
                    .obtenerProductoMenosVendido();
        }

        // ============================
        // PLATO MÁS VENDIDO
        // ============================

        if (
                pregunta.contains("plato")
                        && pregunta.contains("vendido")
        ) {

            return dashboardService
                    .obtenerPlatoMasVendidoTexto();
        }

        // ============================
        // CLIENTES FRECUENTES
        // ============================

        if (
                (pregunta.contains("cliente")
                        && pregunta.contains("frecuente"))
                        || pregunta.contains("mejor cliente")
                        || pregunta.contains("quien compra mas")
                        || pregunta.contains("cliente que mas compra")
        ) {

            return dashboardService
                    .obtenerTopClientesTexto();
        }

        // ============================
        // TOTAL CLIENTES
        // ============================

        if (
                pregunta.contains("cuantos clientes")
                        || pregunta.equals("clientes")
        ) {

            return dashboardService
                    .obtenerTotalClientesTexto();
        }

        // ============================
        // TOTAL PLATOS REGISTRADOS
        // ============================

        if (
                pregunta.equals("platos")
        ) {

            return dashboardService
                    .obtenerTotalPlatosTexto();
        }

        // ============================
        // TOTAL PEDIDOS
        // ============================

        if (
                pregunta.contains("cuantos pedidos")
                        || pregunta.equals("pedidos")
        ) {

            return dashboardService
                    .obtenerPedidosTexto();
        }

        // ============================
        // PRODUCTO A PROMOCIONAR
        // ============================

        if (
                pregunta.contains("promocionar")
                        || pregunta.contains("promocion")
                        || pregunta.contains("recomendar")
                        || pregunta.contains("recomendacion")
        ) {

            return dashboardService
                    .obtenerRecomendacionPromocion();
        }

        // ============================
        // VENTAS TOTALES
        // ============================

        if (
                pregunta.contains("cuanto hemos vendido")
                        || pregunta.contains("ventas totales")
                        || pregunta.equals("ventas")
        ) {

            return dashboardService
                    .obtenerVentasTotalesTexto();
        }

        return "No puedo responder esa consulta todavía. Intenta preguntar sobre ventas, clientes, pedidos, platos o recomendaciones.";
    }
}