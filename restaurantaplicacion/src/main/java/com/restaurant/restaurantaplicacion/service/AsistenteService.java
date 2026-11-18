package com.restaurant.restaurantaplicacion.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AsistenteService {

    @Autowired
    private DashboardService dashboardService;

    public String responderPregunta(String pregunta) {

        pregunta = pregunta.toLowerCase();

        // Plato más vendido
        if (pregunta.contains("plato")
                && pregunta.contains("vendido")) {

            return dashboardService
                    .obtenerPlatoMasVendidoTexto();
        }

        // Cliente frecuente
        if (
    pregunta.contains("cliente")
    && pregunta.contains("frecuente")
    ||
    pregunta.contains("mejor cliente")
    ||
    pregunta.contains("quien compra mas")
    ||
    pregunta.contains("cliente que mas compra")
)

        // Total clientes
        if (pregunta.contains("clientes")) {

            return dashboardService
                    .obtenerTotalClientesTexto();
        }

        // Total platos
        if (pregunta.contains("platos")) {

            return dashboardService
                    .obtenerTotalPlatosTexto();
        }

        // Total pedidos
        if (pregunta.contains("pedido")) {

            return dashboardService
                    .obtenerPedidosTexto();
        }

        // Ventas totales
        if (pregunta.contains("ventas")
                || pregunta.contains("vendido")) {

            return dashboardService
                    .obtenerVentasTotalesTexto();
        }

        return "No puedo responder esa consulta todavía.";
    }
}