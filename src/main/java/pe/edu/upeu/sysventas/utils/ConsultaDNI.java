package pe.edu.upeu.sysventas.utils;

import org.jsoup.Connection;
import org.jsoup.HttpStatusException;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import pe.edu.upeu.sysventas.dto.PersonaDto;

import java.io.IOException;
import java.net.SocketTimeoutException;

public class ConsultaDNI {

    /**
     * Consulta los datos de una persona por DNI o RUC en eldni.com.
     * Retorna null si:
     *  - el servicio no está disponible (HTTP 429, 503, etc.)
     *  - no se encontraron datos para el DNI
     *  - hay un error de red/timeout
     */
    public PersonaDto consultarDNI(String dni) {
        if (dni == null || dni.isBlank()) return null;

        String url = "https://eldni.com/pe/buscar-datos-por-dni";
        try {
            // Paso 1: GET para obtener el _token CSRF
            Connection.Response getResponse = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    .timeout(10_000)
                    .method(Connection.Method.GET)
                    .execute();

            Document doc = getResponse.parse();
            String token = doc.select("input[name=_token]").attr("value");
            if (token.isBlank()) {
                System.err.println("[ConsultaDNI] No se encontró token CSRF en la página");
                return null;
            }

            // Paso 2: POST con el DNI y el token
            Connection.Response postResponse = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    .timeout(10_000)
                    .cookies(getResponse.cookies())
                    .data("_token", token)
                    .data("dni", dni)
                    .method(Connection.Method.POST)
                    .ignoreContentType(true)
                    .execute();

            // Paso 3: parsear la respuesta HTML
            Document resultDoc = Jsoup.parse(postResponse.body());
            Element fila = resultDoc.select("table tbody tr").first();
            if (fila == null) {
                System.out.println("[ConsultaDNI] DNI " + dni + " no encontrado en eldni.com");
                return null;
            }

            Elements celdas = fila.select("td");
            if (celdas.size() < 4) {
                System.out.println("[ConsultaDNI] Respuesta inesperada para DNI " + dni);
                return null;
            }

            PersonaDto personaDto = new PersonaDto();
            personaDto.setDni(celdas.get(0).text());
            personaDto.setNombre(celdas.get(1).text());
            personaDto.setApellidoPaterno(celdas.get(2).text());
            personaDto.setApellidoMaterno(celdas.get(3).text());
            return personaDto;

        } catch (HttpStatusException e) {
            // 429 = Too Many Requests, 503 = Service Unavailable, etc.
            System.err.println("[ConsultaDNI] Servicio no disponible — HTTP " + e.getStatusCode()
                    + " para " + e.getUrl());
            return null;
        } catch (SocketTimeoutException e) {
            System.err.println("[ConsultaDNI] Timeout al consultar DNI " + dni);
            return null;
        } catch (IOException e) {
            System.err.println("[ConsultaDNI] Error de red al consultar DNI " + dni + ": " + e.getMessage());
            return null;
        } catch (Exception e) {
            System.err.println("[ConsultaDNI] Error inesperado: " + e.getMessage());
            return null;
        }
    }
}
