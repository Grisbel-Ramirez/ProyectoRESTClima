import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class ProyectoClimaUT {

    @Test
    void testCiudadValida() {
        // Prueba que una ciudad real devuelva un mensaje de ÉXITO
        try {
            String resultado = ProyectoClima.llamarAPI("Santo Domingo");
            assertTrue(resultado.contains("ÉXITO"), "Deberia retornar exito para Santo Domingo");
        } catch (Exception e) {
            fail("No deberia lanzar excepcion con una ciudad valida");
        }
    }

    @Test
    void testCiudadInexistente() {
        // Prueba que una ciudad falsa devuelva el error 404 
        try {
            String resultado = ProyectoClima.llamarAPI("CiudadImaginaria");
            assertTrue(resultado.contains("404"), "Deberia retornar error 404");
        } catch (Exception e) {
            fail("El error 404 debe manejarse como texto, no como excepcion");
        }
    }
}