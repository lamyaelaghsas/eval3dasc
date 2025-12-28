package api;

import com.sun.net.httpserver.*;
import model.dao.DoctorDAO;
import model.entity.Doctor;
import model.viewmodel.DoctorSearchVM;
import java.io.*;
import java.util.*;

public class DoctorHandler implements HttpHandler
{
    @Override
    public void handle(HttpExchange exchange) throws IOException
    {
        String requestMethod = exchange.getRequestMethod();

        if (requestMethod.equalsIgnoreCase("GET"))
        {
            System.out.println("--- Requete GET recue (liste des medecins) ---");

            Map<String, String> queryParams = parseQueryParams(exchange.getRequestURI().getQuery());
            DoctorSearchVM searchVM = new DoctorSearchVM();

            if (queryParams.containsKey("name"))
            {
                String name = queryParams.get("name");
                System.out.println("Recherche nom : " + name);
                searchVM.setLastName(name);
            }
            if (queryParams.containsKey("specialty"))
            {
                String specialty = queryParams.get("specialty");
                System.out.println("Recherche specialite : " + specialty);
                searchVM.setSpecialty(specialty);
            }

            DoctorDAO dao = DoctorDAO.getInstance();
            ArrayList<Doctor> doctors = dao.load(searchVM);

            // Récupérer la liste des tâches au format JSON
            String jsonResponse = convertDoctorsToJson(doctors);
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

        System.out.println("Envoi de la reponse (" + statusCode + ") : --" + response + "--");
        exchange.sendResponseHeaders(statusCode, response.length());
        OutputStream os = exchange.getResponseBody();
        os.write(response.getBytes());
        os.close();
    }


    private Map<String, String> parseQueryParams(String query)
    {
        Map<String, String> queryParams = new HashMap<>();
        if (query != null)
        {
            String[] params = query.split("&");
            for (String param : params)
            {
                String[] keyValue = param.split("=");
                if (keyValue.length == 2)
                {
                    queryParams.put(keyValue[0], keyValue[1]);
                }
            }
        }
        return queryParams;
    }


    private String convertDoctorsToJson(ArrayList<Doctor> doctors)
    {
        // Convertir la liste des tâches en format JSON
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < doctors.size(); i++)
        {
            Doctor d = doctors.get(i);
            json.append("{");
            json.append("\"id\": ").append(d.getId()).append(",");
            json.append("\"lastName\": \"").append(d.getLastName()).append("\",");
            json.append("\"firstName\": \"").append(d.getFirstName()).append("\",");
            json.append("\"specialtyId\": ").append(d.getSpecialtyId());
            json.append("}");
            if (i < doctors.size() - 1) json.append(",");
        }
        json.append("]");
        return json.toString();
    }
}