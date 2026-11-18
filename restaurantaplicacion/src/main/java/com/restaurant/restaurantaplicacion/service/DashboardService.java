package com.restaurant.restaurantaplicacion.service;

import com.restaurant.restaurantaplicacion.dto.DashboardResumenDTO;
import com.restaurant.restaurantaplicacion.dto.PlatoMasVendidoDTO;
import com.restaurant.restaurantaplicacion.repository.ClienteRepository;
import com.restaurant.restaurantaplicacion.repository.PedidoPlatoRepository;
import com.restaurant.restaurantaplicacion.repository.PedidoRepository;
import com.restaurant.restaurantaplicacion.repository.PlatoRepository;
import com.restaurant.restaurantaplicacion.dto.ClienteFrecuenteDTO;
import com.restaurant.restaurantaplicacion.dto.VentasPorDiaDTO;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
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

    public DashboardResumenDTO obtenerResumen() {

        DashboardResumenDTO dto = new DashboardResumenDTO();

        dto.setTotalClientes(clienteRepository.count());
        dto.setTotalPlatos(platoRepository.count());
        dto.setTotalPedidos(pedidoRepository.count());

        dto.setVentasTotales(
                pedidoRepository.findAll()
                        .stream()
                        .mapToDouble(p -> p.getTotal())
                        .sum()
        );

        return dto;
    }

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
public String obtenerPlatoMasVendidoTexto() {

    List<PlatoMasVendidoDTO> platos =
            obtenerTopPlatos();

    if(platos.isEmpty()) {

        return "No existen ventas registradas.";

    }

    PlatoMasVendidoDTO plato = platos.get(0);

    return "El plato más vendido es "
            + plato.getNombrePlato()
            + " con "
            + plato.getCantidadVendida()
            + " ventas.";
}
public String obtenerClienteFrecuenteTexto() {

    List<ClienteFrecuenteDTO> clientes =
            obtenerClientesFrecuentes();

    if(clientes.isEmpty()) {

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
public String obtenerVentasTotalesTexto() {

    DashboardResumenDTO resumen =
            obtenerResumen();

    return "Las ventas acumuladas son S/ "
            + resumen.getVentasTotales();
}
public String obtenerPedidosTexto() {

    DashboardResumenDTO resumen =
            obtenerResumen();

    return "Actualmente existen "
            + resumen.getTotalPedidos()
            + " pedidos registrados.";
}
public String obtenerTotalClientesTexto() {

    DashboardResumenDTO resumen =
            obtenerResumen();

    return "Actualmente existen "
            + resumen.getTotalClientes()
            + " clientes registrados.";
}
public String obtenerTotalPlatosTexto() {

    DashboardResumenDTO resumen =
            obtenerResumen();

    return "Actualmente existen "
            + resumen.getTotalPlatos()
            + " platos registrados.";
}
}