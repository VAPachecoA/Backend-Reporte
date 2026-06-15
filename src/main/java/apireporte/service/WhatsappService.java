package apireporte.service;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class WhatsappService {

    @Value("${twilio.account.sid}")
    private String accountSid;

    @Value("${twilio.auth.token}")
    private String authToken;

    @Value("${twilio.whatsapp.from}")
    private String fromNumber;

    @Value("${mapbox.token}")
    private String mapboxToken;

    private final RestTemplate restTemplate;

    public WhatsappService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @PostConstruct
    public void init() {
        Twilio.init(accountSid, authToken);
    }

    public String obtenerDireccion(Double latitud, Double longitud) {
        try {
            String url = String.format(
                    "https://api.mapbox.com/geocoding/v5/mapbox.places/%s,%s.json?language=es&access_token=%s",
                    longitud, latitud, mapboxToken);
            java.util.Map response = restTemplate.getForObject(url, java.util.Map.class);
            if (response != null) {
                java.util.List features = (java.util.List) response.get("features");
                if (features != null && !features.isEmpty()) {
                    java.util.Map firstFeature = (java.util.Map) features.get(0);
                    return (String) firstFeature.get("place_name");
                }
            }
        } catch (Exception e) {
            System.err.println("Error obteniendo dirección: " + e.getMessage());
        }
        return String.format("Lat %s, Lng %s", latitud, longitud);
    }

    public void enviarAlerta(String numeroDestino, String mensaje) {
        try {
            Message.creator(
                    new PhoneNumber("whatsapp:" + numeroDestino),
                    new PhoneNumber(fromNumber),
                    mensaje).create();
            System.out.println("WhatsApp enviado a: " + numeroDestino);
        } catch (Exception e) {
            System.err.println("Error enviando WhatsApp: " + e.getMessage());
        }
    }
}