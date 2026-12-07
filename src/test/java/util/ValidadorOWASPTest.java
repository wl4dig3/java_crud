package util;

import model.Paciente;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

class ValidadorOWASPTest {

    @Test
    void acceptsValidPatientAndNormalizesFields() {
        Paciente paciente = pacienteValido();
        paciente.setNombre("  Ana  ");
        paciente.setRut("12345678-5");

        assertNull(ValidadorOWASP.validarPaciente(paciente, true));
        assertEquals("Ana", paciente.getNombre());
        assertEquals("12345678-5", paciente.getRut());
    }

    @Test
    void rejectsNullPatientAndInvalidRut() {
        assertEquals("Datos de paciente inválidos.", ValidadorOWASP.validarPaciente(null, true));

        Paciente paciente = pacienteValido();
        paciente.setRut("12345678-0");
        assertEquals("El RUT ingresado no es válido (use formato 12345678-9).",
                ValidadorOWASP.validarPaciente(paciente, true));
    }

    @Test
    void rejectsInvalidNamesAddressAndPhone() {
        Paciente paciente = pacienteValido();
        paciente.setNombre("A1");
        assertEquals("El nombre debe tener entre 2 y 50 letras válidas.",
                ValidadorOWASP.validarPaciente(paciente, true));

        paciente = pacienteValido();
        paciente.setDireccion("abc");
        assertEquals("La dirección debe tener entre 5 y 100 caracteres válidos.",
                ValidadorOWASP.validarPaciente(paciente, true));

        paciente = pacienteValido();
        paciente.setTelefono("12345");
        assertEquals("El teléfono debe tener formato válido (ej: +56912345678).",
                ValidadorOWASP.validarPaciente(paciente, true));
    }

    @Test
    void sanitizesTextAndAllowsEmptyPhone() {
        Paciente paciente = pacienteValido();
        paciente.setNombre(" Ana<script> ");
        paciente.setTelefono(null);

        assertNull(ValidadorOWASP.validarPaciente(paciente, true));
        assertEquals("Anascript", paciente.getNombre());
        assertEquals("", paciente.getTelefono());
        assertEquals("Ana", ValidadorOWASP.sanitizar("  Ana  "));
    }

    @Test
    void doesNotValidateRutFormatWhenUpdatingPatient() {
        Paciente paciente = pacienteValido();
        paciente.setRut("rut no editable");

        assertNull(ValidadorOWASP.validarPaciente(paciente, false));
        assertFalse(ValidadorOWASP.validarRutChileno("12345678-0"));
    }

    private static Paciente pacienteValido() {
        Paciente paciente = new Paciente();
        paciente.setRut("12345678-5");
        paciente.setNombre("Ana");
        paciente.setApellido("García");
        paciente.setApellido_materno("Pérez");
        paciente.setDireccion("Av. Central 123");
        paciente.setTelefono("+56912345678");
        return paciente;
    }
}