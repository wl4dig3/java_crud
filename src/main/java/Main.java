import dao.PacienteDAO;
import io.javalin.Javalin;
import model.Paciente;
import util.ValidadorOWASP;
import java.sql.SQLException;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        PacienteDAO dao = new PacienteDAO();

        // Lee el puerto asignado por Render/Railway (o usa 8080 en local)
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        // Lee la URL de Netlify desde variable de entorno (o usa localhost en local)
        String frontendUrl = System.getenv().getOrDefault("FRONTEND_URL", "http://localhost:5173");

        Javalin app = Javalin.create(config -> {
            // OWASP: CORS restringido únicamente a localhost y a tu dominio de Netlify
            config.bundledPlugins.enableCors(cors -> {
                cors.addRule(it -> {
                    it.allowHost("http://localhost:5173");
                    if (!"http://localhost:5173".equals(frontendUrl)) {
                        it.allowHost(frontendUrl);
                    }
                });
            });
            // Límite máximo de tamaño de petición (previene ataques DoS por payload gigante)
            config.http.maxRequestSize = 10_000L; // 10 KB
        }).start("0.0.0.0", port);

        // Cabeceras básicas de seguridad HTTP
        app.before(ctx -> {
            ctx.header("X-Content-Type-Options", "nosniff");
            ctx.header("X-Frame-Options", "DENY");
        });

        // Endpoint de salud para verificar que el servidor está vivo en la nube
        app.get("/", ctx -> ctx.json(Map.of("estado", "API CESFAM operativa")));

        // GET: Listar pacientes
        app.get("/api/pacientes", ctx -> {
            try {
                ctx.json(dao.listarTodos());
            } catch (SQLException e) {
                ctx.status(500).json(Map.of("error", "Error interno al consultar los registros."));
            }
        });

        // POST: Crear paciente
        app.post("/api/pacientes", ctx -> {
            try {
                Paciente nuevo = ctx.bodyAsClass(Paciente.class);
                String errorValidacion = ValidadorOWASP.validarPaciente(nuevo, true);
                if (errorValidacion != null) {
                    ctx.status(400).json(Map.of("error", errorValidacion));
                    return;
                }
                dao.insertar(nuevo);
                ctx.status(201).json(Map.of("mensaje", "Paciente registrado correctamente"));
            } catch (SQLException e) {
                if ("23505".equals(e.getSQLState())) {
                    ctx.status(409).json(Map.of("error", "El RUT ya se encuentra registrado en el sistema."));
                } else {
                    ctx.status(500).json(Map.of("error", "No se pudo guardar el paciente."));
                }
            } catch (Exception e) {
                ctx.status(400).json(Map.of("error", "Formato de solicitud inválido."));
            }
        });

        // PUT: Actualizar paciente
        app.put("/api/pacientes/{id}", ctx -> {
            try {
                int id = Integer.parseInt(ctx.pathParam("id"));
                Paciente editado = ctx.bodyAsClass(Paciente.class);
                String errorValidacion = ValidadorOWASP.validarPaciente(editado, false);
                if (errorValidacion != null) {
                    ctx.status(400).json(Map.of("error", errorValidacion));
                    return;
                }
                if (dao.actualizar(id, editado)) {
                    ctx.json(Map.of("mensaje", "Paciente actualizado correctamente"));
                } else {
                    ctx.status(404).json(Map.of("error", "Paciente no encontrado."));
                }
            } catch (NumberFormatException e) {
                ctx.status(400).json(Map.of("error", "ID de paciente inválido."));
            } catch (SQLException e) {
                ctx.status(500).json(Map.of("error", "Error interno al actualizar el registro."));
            }
        });

        // DELETE: Eliminar paciente
        app.delete("/api/pacientes/{id}", ctx -> {
            try {
                int id = Integer.parseInt(ctx.pathParam("id"));
                if (dao.eliminar(id)) {
                    ctx.json(Map.of("mensaje", "Paciente eliminado correctamente"));
                } else {
                    ctx.status(404).json(Map.of("error", "Paciente no encontrado."));
                }
            } catch (NumberFormatException e) {
                ctx.status(400).json(Map.of("error", "ID de paciente inválido."));
            } catch (SQLException e) {
                ctx.status(500).json(Map.of("error", "Error interno al eliminar el registro."));
            }
        });
    }
}
