package api;

import com.sun.net.httpserver.*;
import model.dao.SpecialtyDAO;
import model.entity.Specialty;
import java.io.*;
import java.util.ArrayList;

public class SpecialtyHandler implements HttpHandler
{
    @Override
    public void handle(HttpExchange exchange) throws IOException
    {
        String requestMethod = exchange.getRequestMethod();

        if (requestMethod.equalsIgnoreCase("GET"))
        {
            System.out.println("--- Requete GET recue (obtenir la liste des specialites) ---");

            SpecialtyDAO dao = SpecialtyDAO.getInstance();
            ArrayList<Specialty> specialties = dao.load();

            // Récupérer la liste des tâches au format JSON
            String jsonResponse = convertSpecialtiesToJson(specialties);
            sendResponse(exchange, 200, jsonResponse);
        }
        else
        {
            sendResponse(exchange, 405, "Methode non autorisee");
        }
    }


    private void sendResponse(HttpExchange exchange, int statusCode, String response) throws IOException
    {
        // CORS (Cross-Origin Resource Sharing)
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, DELETE, PUT");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
        exchange.getResponseHeaders().set("Content-Type", "application/json");

        System.out.println("Envoi de la réponse (" + statusCode + ") : --" + response + "--");
        exchange.sendResponseHeaders(statusCode, response.length());
        OutputStream os = exchange.getResponseBody();
        os.write(response.getBytes());
        os.close();
    }


    private String convertSpecialtiesToJson(ArrayList<Specialty> specialties)
    {
        // Convertir la liste des tâches en format JSON
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < specialties.size(); i++)
        {
            Specialty s = specialties.get(i);
            json.append("{\"id\": ").append(s.getId()).append(", \"name\": \"").append(s.getName()).append("\"}");;
            if (i < specialties.size() - 1) json.append(",");
        }
        json.append("]");
        return json.toString();
    }


}