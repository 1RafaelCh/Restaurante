package com.restaurant.restaurantaplicacion.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.restaurant.restaurantaplicacion.dto.CrearUsuarioRequest;
import com.restaurant.restaurantaplicacion.model.Rol;
import com.restaurant.restaurantaplicacion.model.Usuario;
import com.restaurant.restaurantaplicacion.repository.UsuarioRepository;

import java.util.Optional;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class AsistenteService {
    @Autowired
    private UsuarioRepository usuarioRepository;
    @Autowired
    private UsuarioService usuarioService;
    @Autowired
    private ClienteService clienteService;
    @Autowired
    private DashboardService dashboardService;

    public String responderPregunta(String pregunta) {
         String preguntaOriginal = pregunta;
if (

    pregunta.toLowerCase().contains("registrar cliente")

    ||

    pregunta.toLowerCase().contains("crear cliente")

)
 {

    try {

        String textoOriginal = pregunta;

        Pattern pattern = Pattern.compile(
                "(dni)\\s+(\\d+)\\s+(.+)",
                Pattern.CASE_INSENSITIVE
        );

        Matcher matcherCliente =
                pattern.matcher(textoOriginal);

        if (matcherCliente.find()) {

            String tipoDocumento =
                    matcherCliente.group(1)
                            .toUpperCase();

            String numeroDocumento =
                    matcherCliente.group(2);
        if (numeroDocumento.length() != 8) {

    return """
⚠ El DNI debe contener exactamente 8 dígitos.
""";

}

            String nombres =
                    matcherCliente.group(3);

            clienteService.registrarCliente(
                    tipoDocumento,
                    numeroDocumento,
                    nombres
            );

            return """
✅ Cliente registrado correctamente

📄 Documento: %s

👤 Nombre: %s
"""
.formatted(
                    numeroDocumento,
                    nombres
            );

        }

        return """
Formato incorrecto.

Ejemplo:
Registrar cliente DNI 73172752 Juan Perez Gomez
""";

    } catch (Exception e) {

    if ("YA_EXISTE_DNI".equals(
            e.getMessage()
    )) {

        return """
⚠ Ya existe un cliente registrado con ese DNI.
""";

    }

    return """
❌ Ocurrió un error al registrar el cliente.
""";

}

}
// ============================
// CREAR USUARIO
// ============================

if (

    pregunta.toLowerCase()
            .startsWith("crear usuario")

) {

    try {

        Pattern pattern = Pattern.compile(
                "crear usuario\\s+" +
                "(administrador|cajero|mesero|cocinero)\\s+" +
                "(\\S+)\\s+" +
                "(\\S+)",
                Pattern.CASE_INSENSITIVE
        );

        Matcher matcherUsuario =
                pattern.matcher(pregunta);

        if (!matcherUsuario.find()) {

            return """
⚠ Formato incorrecto.

Ejemplo:

Crear usuario CAJERO caja2 123456
""";

        }

        String rol =
                matcherUsuario.group(1)
                        .toUpperCase();

        String usuario =
                matcherUsuario.group(2);

        String password =
                matcherUsuario.group(3);

        CrearUsuarioRequest request =
                new CrearUsuarioRequest();

        request.setUsuario(usuario);
        request.setContrasena(password);
        request.setRol(
                Rol.valueOf(rol)
        );

        usuarioService
                .crearUsuario(
                        request
                );

        return """
✅ Usuario creado correctamente

👤 Usuario: %s

🛡️ Rol: %s
"""
.formatted(
                usuario,
                rol
        );

    } catch (Exception e) {

        return "⚠ " + e.getMessage();

    }

}
// ============================
// ELIMINAR USUARIO
// ============================

if (pregunta.toLowerCase().startsWith("eliminar usuario")) {

    try {

        Pattern pattern = Pattern.compile(
                "eliminar usuario\\s+(\\S+)",
                Pattern.CASE_INSENSITIVE
        );

        Matcher matcher = pattern.matcher(pregunta);

        if (!matcher.find()) {

            return """
                    ⚠ Formato incorrecto.

                    Ejemplo:

                    Eliminar usuario caja2
                    """;
        }

        String nombreUsuario = matcher.group(1);

        Optional<Usuario> usuarioOpt =
                usuarioRepository.findByUsuario(nombreUsuario);

        if (usuarioOpt.isEmpty()) {

            return """
                    ⚠ No existe el usuario %s
                    """.formatted(nombreUsuario);
        }

        Usuario usuario = usuarioOpt.get();

        usuarioService.eliminarUsuario(usuario.getId());

        return """
                ✅ Usuario eliminado correctamente

                👤 Usuario: %s
                """.formatted(nombreUsuario);

    } catch (Exception e) {

        return "⚠ " + e.getMessage();
    }
}
// ============================
// EDITAR USUARIO
// ============================

if (pregunta.toLowerCase().startsWith("editar usuario")) {

    try {

        Pattern pattern = Pattern.compile(
                "editar usuario\\s+(\\S+)(.*)",
                Pattern.CASE_INSENSITIVE
        );

        Matcher matcher = pattern.matcher(pregunta);

        if (!matcher.find()) {

            return """
                    ⚠ Formato incorrecto.

                    Ejemplos:

                    Editar usuario caja2 rol MESERO

                    Editar usuario caja2 password 123456

                    Editar usuario caja2 rol MESERO password 123456
                    """;
        }

        String nombreUsuario = matcher.group(1);

        String cambios = matcher.group(2);

        Optional<Usuario> usuarioOpt =
                usuarioRepository.findByUsuario(nombreUsuario);

        if (usuarioOpt.isEmpty()) {

            return """
                    ⚠ No existe el usuario %s
                    """
                    .formatted(nombreUsuario);
        }

        Usuario usuarioActual = usuarioOpt.get();

        String rolAnterior =
                usuarioActual.getRol().name();

        String nuevoRol =
                rolAnterior;

        String nuevaPassword =
                null;

        boolean cambioRol =
                false;

        boolean cambioPassword =
                false;

        // Buscar nuevo rol

        Pattern rolPattern = Pattern.compile(
                "rol\\s+(administrador|cajero|mesero|cocinero)",
                Pattern.CASE_INSENSITIVE
        );

        Matcher rolMatcher =
                rolPattern.matcher(cambios);

        if (rolMatcher.find()) {

            nuevoRol =
                    rolMatcher.group(1).toUpperCase();

            cambioRol =
                    !rolAnterior.equals(nuevoRol);
        }

        // Buscar nueva contraseña

        Pattern passPattern = Pattern.compile(
                "password\\s+(\\S+)",
                Pattern.CASE_INSENSITIVE
        );

        Matcher passMatcher =
                passPattern.matcher(cambios);

        if (passMatcher.find()) {

            nuevaPassword =
                    passMatcher.group(1);

            cambioPassword =
                    true;
        }

        if (!cambioRol && !cambioPassword) {

            return """
                    ⚠ Debe indicar al menos un cambio.

                    Ejemplos:

                    Editar usuario caja2 rol MESERO

                    Editar usuario caja2 password 123456

                    Editar usuario caja2 rol MESERO password 123456
                    """;
        }

        CrearUsuarioRequest request =
                new CrearUsuarioRequest();

        request.setUsuario(
                usuarioActual.getUsuario()
        );

        request.setRol(
                Rol.valueOf(nuevoRol)
        );

        request.setContrasena(
                cambioPassword
                        ? nuevaPassword
                        : null
        );

        usuarioService.actualizarUsuario(
                usuarioActual.getId(),
                request
        );

        StringBuilder mensaje =
                new StringBuilder();

        mensaje.append("✅ Usuario actualizado correctamente\n\n");

        mensaje.append("👤 Usuario: ")
               .append(nombreUsuario)
               .append("\n");

        if (cambioRol) {

            mensaje.append("🛡️ Rol actualizado\n");
            mensaje.append("De: ")
                   .append(rolAnterior)
                   .append("\n");
            mensaje.append("A: ")
                   .append(nuevoRol)
                   .append("\n");
        }

        if (cambioPassword) {

            mensaje.append("🔑 Contraseña actualizada\n\n");
        }

        return mensaje.toString();

    } catch (Exception e) {

        return "⚠ " + e.getMessage();
    }
}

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
// MEJOR CLIENTE DEL MES
// ============================

for (int i = 0; i < meses.length; i++) {

    if (

        pregunta.contains(meses[i])

        &&

        (

            pregunta.contains("mejor cliente")

            ||

            pregunta.contains("cliente destacado")

            ||

            pregunta.contains("cliente top")

            ||

            pregunta.contains("cliente del mes")

        )

    ) {

        return dashboardService
                .obtenerMejorClientePorMes(
                        i + 1,
                        meses[i]
                );

    }

}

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

            pregunta.contains("platos")
            ||
            pregunta.contains("consumieron")
            ||
            pregunta.contains("consumidos")
            ||
            pregunta.contains("vendieron")
            ||
            pregunta.contains("vendidos")

        )

    )
    
    {

        return dashboardService
                .obtenerPlatosPorMes(
                        i + 1,
                        meses[i]
                );

    }

}
// ============================
// VENTAS POR MES
// ============================

for (int i = 0; i < meses.length; i++) {

    if (

        pregunta.contains(meses[i])

        &&

        (

            pregunta.contains("ventas")

            ||

            pregunta.contains("vendio")

            ||

            pregunta.contains("vendieron")

            ||

            pregunta.contains("facturacion")

        )

    ) {

        return dashboardService
                .obtenerVentasPorMes(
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
// REPORTE EJECUTIVO POR MES
// ============================

for (int i = 0; i < meses.length; i++) {

    if (

        pregunta.contains(meses[i])

        &&

        (
        pregunta.contains("reporte ejecutivo")
        ||
        pregunta.contains("informe ejecutivo")
        ||
        pregunta.contains("reporte gerencial")
        ||
        pregunta.contains("reporte del mes")
        ||
        pregunta.contains("resumen ejecutivo")
        )

    ) {

        return dashboardService
                .obtenerReporteEjecutivo(
                        i + 1,
                        meses[i]
                );

    }

}
// ============================
// DIAGNÓSTICO DEL MES
// ============================

for (int i = 0; i < meses.length; i++) {

    if (

        pregunta.contains(meses[i])

        &&

        (

            pregunta.contains("diagnostico")

            ||

            pregunta.contains("como estuvo")

            ||

            pregunta.contains("analiza")

            ||

            pregunta.contains("analisis")

        )

    ) {

        return dashboardService
                .obtenerDiagnosticoMes(
                        i + 1,
                        meses[i]
                );

    }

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
// DECISIONES RECOMENDADAS
// ============================

if (

    pregunta.contains("decisiones")

    ||

    pregunta.contains("que decisiones")

    ||

    pregunta.contains("decisiones recomendadas")

    ||

    pregunta.contains("acciones recomendadas")

    ||

    pregunta.contains("que deberia hacer")

) {

    return dashboardService
            .obtenerDecisionesRecomendadas();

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
// MEJOR MES
// ============================

if (

    pregunta.contains("mejor mes")

    ||

    pregunta.contains("mes con mayores ventas")

    ||

    pregunta.contains("mes mas rentable")

    ||

    pregunta.contains("mes con mas ventas")

) {

    return dashboardService
            .obtenerMejorMes();

}
// ============================
// PEOR MES
// ============================

if (

    pregunta.contains("peor mes")

    ||

    pregunta.contains("mes con menos ventas")

    ||

    pregunta.contains("mes menos rentable")

    ||

    pregunta.contains("mes con menor rendimiento")

) {

    return dashboardService
            .obtenerPeorMes();

}
if (pregunta.contains("compara")
        || pregunta.contains("comparar")
        || pregunta.contains("comparacion")) {

    Integer primerMes = null;
    Integer segundoMes = null;

    String nombreMes1 = "";
    String nombreMes2 = "";

    for (int i = 0; i < meses.length; i++) {

        if (pregunta.contains(meses[i])) {

            if (primerMes == null) {

                primerMes = i + 1;
                nombreMes1 = meses[i];

            } else {

                segundoMes = i + 1;
                nombreMes2 = meses[i];

            }
        }
    }

    if (primerMes != null && segundoMes != null) {

        return dashboardService
                .obtenerComparacionMeses(
                        primerMes,
                        nombreMes1,
                        segundoMes,
                        nombreMes2
                );

    }

}
// ============================
// EVOLUCIÓN DE VENTAS
// ============================

if (

    pregunta.contains("evolucion de ventas")

    ||

    pregunta.contains("como evolucionaron las ventas")

    ||

    pregunta.contains("tendencia de ventas")

    ||

    pregunta.contains("como han crecido las ventas")

) {

    return dashboardService
            .obtenerEvolucionVentas();

}
// ============================
// ALERTAS DEL NEGOCIO
// ============================

if (

    pregunta.contains("problema")

    ||

    pregunta.contains("alerta")

    ||

    pregunta.contains("riesgo")

    ||

    pregunta.contains("existe algun problema")

    ||

    pregunta.contains("que deberia preocuparme")

) {

    return dashboardService
            .obtenerAlertasNegocio();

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