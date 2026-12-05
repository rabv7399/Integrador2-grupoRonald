package com.deliciasperuanas.backend.config;

import com.deliciasperuanas.backend.entity.*;
import com.deliciasperuanas.backend.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.support.TransactionTemplate;
import java.math.BigDecimal;

/**
 * Datos iniciales del restaurante. Solo perfil local y MySQL local conocido.
 * No modifica productos, inventario, usuarios ni contraseñas ya existentes.
 */
@Configuration
@Profile({"local", "laboratorio"})
public class DatosInicialesLocal {
    private record Plato(String codigo, String nombre, String descripcion,
                         String categoria, String precio, int porciones) {}
    private static final Plato[] CARTA = {
        new Plato("DP-001", "Lomo Saltado", "Salteado peruano", "ALMUERZO", "25.00", 30),
        new Plato("DP-002", "Ají de Gallina", "Crema peruana de ají amarillo", "ALMUERZO", "22.00", 20),
        new Plato("DP-003", "Chicha Morada", "Bebida de maíz morado", "BEBIDAS", "8.00", 25),
        new Plato("DP-004", "Anticucho", "Brochetas a la parrilla", "CENA", "18.00", 12),
        new Plato("DP-005", "Rocoto Relleno", "Especialidad arequipeña de rocoto con carne y queso", "ALMUERZO", "33.00", 18),
        new Plato("DP-006", "Papa a la Huancaína", "Papas con salsa cremosa de ají amarillo", "ALMUERZO", "35.00", 12),
        new Plato("DP-007", "Ceviche", "Pescado marinado con limón, cebolla y ají", "ALMUERZO", "32.00", 15),
        new Plato("DP-008", "Tacacho con Cecina", "Plátano verde y cecina amazónica", "ALMUERZO", "35.00", 15),
        new Plato("DP-009", "Juane", "Arroz con pollo y especias envuelto en bijao", "ALMUERZO", "30.00", 16),
        new Plato("DP-010", "Parrillada de Chancho/Pollo/Res", "Carnes a la parrilla", "CENA", "30.00", 12),
        new Plato("DP-011", "Arroz Chaufa", "Arroz salteado estilo chifa", "CENA", "23.00", 18),
        new Plato("DP-012", "Caldo de Gallina", "Sopa peruana tradicional", "CENA", "25.00", 12),
        new Plato("DP-013", "Maracuyá", "Refresco de maracuyá", "BEBIDAS", "0.00", 0),
        new Plato("DP-014", "Chicha de Jora", "Bebida tradicional de maíz", "BEBIDAS", "0.00", 0),
        new Plato("DP-015", "Infusiones de té y mate", "Infusiones calientes", "BEBIDAS", "0.00", 0),
        new Plato("DP-016", "Gaseosas Coca-Cola e Inca Kola", "Refrescos gaseosos", "BEBIDAS", "0.00", 0),
        new Plato("DP-017", "Escocesa", "Bebida de la carta original", "BEBIDAS", "0.00", 0),
        new Plato("DP-018", "Pisco Sour", "Cóctel peruano", "BEBIDAS", "20.00", 8),
        new Plato("DP-019", "Chilcano", "Cóctel tradicional de pisco", "BEBIDAS", "20.00", 8),
        new Plato("DP-020", "Sangría", "Bebida de vino y frutas", "BEBIDAS", "20.00", 8),
        new Plato("DP-021", "Cusqueña", "Cerveza de la carta original", "BEBIDAS", "15.00", 8),
        new Plato("DP-022", "Vino Parras y Reyes", "Vino de la carta original", "BEBIDAS", "23.00", 8)
    };

    @Bean
    ApplicationRunner prepararDatosLocales(
            UsuarioRepository usuarios, CategoriaRepository categorias,
            ProductoRepository productos, InventarioPlatoRepository inventarios,
            MesaRepository mesas, ConfiguracionLocalRepository locales,
            PasswordEncoder encoder, TransactionTemplate transaction,
            org.springframework.core.env.Environment environment,
            @Value("${spring.datasource.url}") String databaseUrl,
            @Value("${DELICIAS_LOCAL_PASSWORD:}") String password,
            @Value("${DELICIAS_TI_PASSWORD:}") String claveTecnica) {
        return args -> {
            boolean lab=environment.acceptsProfiles(
                org.springframework.core.env.Profiles.of("laboratorio"));
            String urlPermitida=lab
                ? "jdbc:mysql://127.0.0.1:3312/delicias_laboratorio"
                : "jdbc:mysql://127.0.0.1:3311/delicias_peruanas";
            if (!databaseUrl.equals(urlPermitida)
                    && !( !lab && databaseUrl.equals(
                        "jdbc:mysql://localhost:3311/delicias_peruanas"))) {
                throw new IllegalStateException(
                    "Base de datos inesperada para el perfil seleccionado");
            }
            if (lab && (claveTecnica == null || claveTecnica.length() < 11)) {
                throw new IllegalStateException(
                    "DELICIAS_TI_PASSWORD es obligatoria en el laboratorio (11 caracteres o mas)");
            }
            if (password.length() < 10) {
                throw new IllegalStateException(
                    "Configure DELICIAS_LOCAL_PASSWORD con 10 caracteres o más");
            }
            transaction.executeWithoutResult(status -> {
                Categoria almuerzo = categoria(categorias, "ALMUERZO", "COMIDA");
                Categoria cena = categoria(categorias, "CENA", "COMIDA");
                Categoria bebidas = categoria(categorias, "BEBIDAS", "BEBIDA");
                for (Plato p : CARTA) {
                    Categoria cat = switch (p.categoria()) {
                        case "ALMUERZO" -> almuerzo;
                        case "CENA" -> cena;
                        default -> bebidas;
                    };
                    Producto producto = productos.findByCodigo(p.codigo()).orElseGet(() -> {
                        Producto nuevo = new Producto();
                        nuevo.setCodigo(p.codigo());
                        nuevo.setNombre(p.nombre());
                        nuevo.setDescripcion(p.descripcion());
                        nuevo.setPrecio(new BigDecimal(p.precio()));
                        nuevo.setDisponible(p.porciones() > 0);
                        nuevo.setCategoria(cat);
                        return productos.save(nuevo);
                    });
                    if (inventarios.findByProductoId(producto.getId()).isEmpty()) {
                        InventarioPlato inv = new InventarioPlato();
                        inv.setProducto(producto);
                        inv.setTotalPreparado(p.porciones());
                        inventarios.save(inv);
                    }
                }
                for (int numero = 1; numero <= 15; numero++) {
                    final int n = numero;
                    if (mesas.findByNumero(n).isEmpty()) {
                        Mesa mesa = new Mesa();
                        mesa.setNumero(n);
                        mesa.setCapacidad(4);
                        mesa.setEstado("DISPONIBLE");
                        mesas.save(mesa);
                    }
                }
                usuario(usuarios, encoder, "Administrador", "admin@delicias.local", "ADMIN", password);
                usuario(usuarios, encoder, "Cliente", "cliente@delicias.local", "CLIENTE", password);
                usuario(usuarios, encoder, "Mozo", "mozo@delicias.local", "MOZO", password);
                usuario(usuarios, encoder, "Cocinero", "cocinero@delicias.local", "COCINERO", password);
                usuario(usuarios, encoder, "Caja", "caja@delicias.local", "CAJA", password);
                usuario(usuarios, encoder, "Supervisor", "supervisor@delicias.local", "SUPERVISOR", password);
                // Una cuenta técnica independiente del administrador del restaurante.
                // Solo se crea bajo perfil local, con una contraseña exclusiva suministrada
                // por variable de entorno y sin modificar usuarios existentes.
                if (!usuarios.existsByCorreo("soporte@delicias.local")
                        && claveTecnica != null && !claveTecnica.isBlank()) {
                    if (claveTecnica.length() < 11) {
                        throw new IllegalStateException(
                            "DELICIAS_TI_PASSWORD requiere al menos 11 caracteres");
                    }
                    usuario(usuarios, encoder, "Soporte TI", "soporte@delicias.local",
                        "SOPORTE_TI", claveTecnica);
                }
                if (!locales.existsById(1L)) locales.save(new ConfiguracionLocal());
            });
            System.out.println(lab
                ? "Laboratorio TI: datos separados de prueba verificados."
                : "Delicias Peruanas: datos iniciales locales verificados.");
        };
    }

    private Categoria categoria(CategoriaRepository repo, String nombre, String tipo) {
        return repo.findAll().stream()
            .filter(c -> nombre.equals(c.getNombre())).findFirst().orElseGet(() -> {
                Categoria c = new Categoria();
                c.setNombre(nombre);
                c.setTipo(tipo);
                c.setDescripcion("Carta de Delicias Peruanas");
                return repo.save(c);
            });
    }
    private void usuario(UsuarioRepository repo, PasswordEncoder encoder,
                         String nombre, String correo, String rol, String password) {
        if (repo.existsByCorreo(correo)) return;
        Usuario u = new Usuario();
        u.setNombre(nombre);
        u.setCorreo(correo);
        u.setRol(rol);
        u.setActivo(true);
        u.setPassword(encoder.encode(password));
        repo.save(u);
    }
}
