import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Scanner;
import org.json.JSONObject; // Importación de la librería jar que tienes

/**
 * Proyecto: Consultor de Clima REST con Procesamiento JSON
 * Materia: Laboratorio de Programación II
 */
public class ProyectoClima {

    private static final String API_KEY = "2dead67dde1116fa003d3f828aae2795"; 

    public static void main(String[] args) {
        Scanner sn = new Scanner(System.in);
        System.out.println("--- CONSULTOR CLIMATOLOGICO  ---");
        System.out.print("Ingrese el nombre de la ciudad: ");
        String ciudad = sn.nextLine();
        
        try {
            String respuesta = llamarAPI(ciudad);
            
            // Verificamos si la respuesta fue exitosa antes de procesar el JSON
            if (respuesta.startsWith("ÉXITO:")) {
                // Extraemos solo el contenido JSON eliminando el prefijo "ÉXITO: "
                String jsonRaw = respuesta.replace("ÉXITO: ", "");
                
                // Creamos el objeto JSON
                JSONObject objetoPrincipal = new JSONObject(jsonRaw);
                
                // Extraemos datos específicos del JSON
                String nombreCiudad = objetoPrincipal.getString("name");
                JSONObject main = objetoPrincipal.getJSONObject("main");
                double temperatura = main.getDouble("temp");
                int humedad = main.getInt("humidity");
                String descripcion = objetoPrincipal.getJSONArray("weather")
                                     .getJSONObject(0).getString("description");
                JSONObject sys = objetoPrincipal.getJSONObject("sys"); // Primero obtenemos el objeto 'sys'
                String pais = sys.getString("country"); // Luego extraemos el código del país
                System.out.println("Pais:         " + pais); // Lo imprimimos con buena ortografía

                // Presentación ordenada de los datos
                System.out.println("\n====================================");
                System.out.println("   RESULTADOS DEL CLIMA ACTUAL      ");
                System.out.println("====================================");
                System.out.println(" Ciudad:      " + nombreCiudad);
                System.out.println(" Temperatura: " + temperatura + "°C");
                System.out.println(" Humedad:     " + humedad + "%");
                System.out.println(" Estado:      " + descripcion);
                System.out.println("====================================");
                
            } else {
                // Si hubo un error (404 u otro), imprimimos el mensaje de error directamente
                System.out.println("\n" + respuesta);
            }
            
        } catch (Exception e) {
            // Manejo de excepciones de red o errores de parseo
            System.err.println("\nError critico: " + e.getMessage());
        } finally {
            sn.close();
        }
    }

    /**
     * Implementación Práctica: Consumo de API REST
     */
    public static String llamarAPI(String ciudad) throws Exception {
        // 1. Construcción de la URL (Interoperabilidad REST)
        String url = "https://api.openweathermap.org/data/2.5/weather?q=" 
                     + ciudad.replace(" ", "%20") + "&appid=" + API_KEY + "&units=metric";

        // 2. Cliente y Petición
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .build();

        // 3. Envío y recepción
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        // 4. Manejo de códigos de estado (Objetivo: Evaluación de errores)
        if (response.statusCode() == 200) {
            return "ÉXITO: " + response.body();
        } else if (response.statusCode() == 404) {
            return "ERROR: Ciudad no encontrada (Codigo 404).";
        } else if (response.statusCode() == 401) {
            return "ERROR: API Key no valida o aun no activa (Codigo 401).";
        } else {
            return "ERROR: El servidor respondio con codigo " + response.statusCode();
        }
    }
}