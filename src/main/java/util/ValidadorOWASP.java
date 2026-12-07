package util;

import model.Paciente;
import java.util.regex.Pattern;

public class ValidadorOWASP {

    // Permite letras con tildes, ñ y espacios (previene inyección de etiquetas HTML/Scripts)
    private static final Pattern PATRON_TEXTO = Pattern.compile("^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]{2,50}$");
    // Permite letras, números, espacios, puntos, comas y # para direcciones
    private static final Pattern PATRON_DIRECCION = Pattern.compile("^[a-zA-Z0-9áéíóúÁÉÍÓÚñÑ\\s.,#-]{5,100}$");
    // Formato teléfono chileno opcional (+56912345678 o 912345678)
    private static final Pattern PATRON_TELEFONO = Pattern.compile("^(\\+?56)?9\\d{8}$");

    public static String sanitizar(String input) {
        if (input == null) return "";
        // Elimina espacios extremos y borra caracteres peligrosos (<, >, ", ', ;)
        return input.trim().replaceAll("[<>\"';]", "");
    }

    public static String validarPaciente(Paciente p, boolean esNuevo) {
        if (p == null) return "Datos de paciente inválidos.";

        p.setRut(sanitizar(p.getRut()).toUpperCase());
        p.setNombre(sanitizar(p.getNombre()));
        p.setApellido(sanitizar(p.getApellido()));
        p.setApellido_materno(sanitizar(p.getApellido_materno()));
        p.setDireccion(sanitizar(p.getDireccion()));
        p.setTelefono(sanitizar(p.getTelefono()));

        if (esNuevo && !validarRutChileno(p.getRut())) {
            return "El RUT ingresado no es válido (use formato 12345678-9).";
        }
        if (!PATRON_TEXTO.matcher(p.getNombre()).matches()) {
            return "El nombre debe tener entre 2 y 50 letras válidas.";
        }
        if (!PATRON_TEXTO.matcher(p.getApellido()).matches()) {
            return "El apellido paterno debe tener entre 2 y 50 letras válidas.";
        }
        if (!PATRON_TEXTO.matcher(p.getApellido_materno()).matches()) {
            return "El apellido materno debe tener entre 2 y 50 letras válidas.";
        }
        if (!PATRON_DIRECCION.matcher(p.getDireccion()).matches()) {
            return "La dirección debe tener entre 5 y 100 caracteres válidos.";
        }
        if (!p.getTelefono().isEmpty() && !PATRON_TELEFONO.matcher(p.getTelefono()).matches()) {
            return "El teléfono debe tener formato válido (ej: +56912345678).";
        }

        return null; // null indica que pasó todas las validaciones
    }

    // Algoritmo oficial Módulo 11 para RUT chileno
    public static boolean validarRutChileno(String rut) {
        if (rut == null || !rut.matches("^\\d{7,8}-[0-9K]$")) return false;
        String[] partes = rut.split("-");
        int numero = Integer.parseInt(partes[0]);
        char dvIngresado = partes[1].charAt(0);

        int m = 0, s = 1;
        for (; numero != 0; numero /= 10) {
            s = (s + numero % 10 * (9 - m++ % 6)) % 11;
        }
        char dvCalculado = (char) (s != 0 ? s + 47 : 75);
        return dvIngresado == dvCalculado;
    }
}
