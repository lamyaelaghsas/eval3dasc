package api;

import com.sun.net.httpserver.*;
import model.dao.PatientDAO;
import model.entity.Patient;
import model.viewmodel.PatientSearchVM;
import java.io.*;
import java.sql.Date;
import java.util.*;

public class PatientHandler implements HttpHandler
{
    @Override
    public void handle(HttpExchange exchange) throws IOException
    {
        String requestMethod = exchange.getRequestMethod();

        if (requestMethod.equalsIgnoreCase("POST"))
        {
            System.out.println("--- Requête POST reçue (ajout) ---");

            // Ajouter une nouvelle tâche
            String requestBody = readRequestBody(exchange);
            System.out.println("requestBody = " + requestBody);

            Map<String, String> params = parseBodyParams(requestBody);

            String lastName = params.get("lastName");
            String firstName = params.get("firstName");
            String patientIdStr = params.get("patientId");
            String newPatientStr = params.get("newPatient");
            boolean newPatient = "true".equalsIgnoreCase(newPatientStr);

            PatientDAO dao = PatientDAO.getInstance();

            if (newPatient)
            {
                // verif si deja exisant
                PatientSearchVM checkVM = new PatientSearchVM();
                checkVM.setLastName(lastName);
                checkVM.setFirstName(firstName);
                ArrayList<Patient> existingPatients = dao.load(checkVM);

                if (!existingPatients.isEmpty()) {
                    String response = "{\"success\": false, \"message\": \"Patient existant\"}";
                    sendResponse(exchange, 404, response);
                    return;
                }

                Patient p = new Patient();
                p.setLastName(lastName);
                p.setFirstName(firstName);
                dao.save(p);

                String response = "{\"success\": true, \"message\": \"Nouveau patient ajoute \", \"patientId\": " + p.getId() + "}";
                sendResponse(exchange, 201, response);
            }
            else
            {
                PatientSearchVM searchVM = new PatientSearchVM();
                if (patientIdStr != null && !patientIdStr.isEmpty())
                {
                    searchVM.setId(Integer.parseInt(patientIdStr));
                }
                ArrayList<Patient> patients = dao.load(searchVM);

                if (patients.size() > 0)
                {
                    Patient p = patients.get(0);

                    // verif nom ET prenom correspondent
                    if (p.getLastName().equalsIgnoreCase(lastName) && p.getFirstName().equalsIgnoreCase(firstName))
                    {
                        String response = "{\"success\": true, \"message\": \"Patient existant\", \"patientId\": " + p.getId() + "}";
                        sendResponse(exchange, 200, response);
                    }
                    else
                    {
                        String response = "{\"success\": false, \"message\": \"Nom ou prénom incorrect\"}";
                        sendResponse(exchange, 401, response);
                    }
                }
                else
                {
                    String response = "{\"success\": false, \"message\": \"Patient non trouve\"}";
                    sendResponse(exchange, 404, response);
                }
            }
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


    private String readRequestBody(HttpExchange exchange) throws IOException
    {
        BufferedReader reader = new BufferedReader(new InputStreamReader(exchange.getRequestBody()));
        StringBuilder requestBody = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null)
        {
            requestBody.append(line);
        }
        reader.close();
        return requestBody.toString();
    }


    private Map<String, String> parseBodyParams(String body)
    {
        Map<String, String> params = new HashMap<>();
        if (body != null)
        {
            //JSON
            if (body.trim().startsWith("{")) {
                body = body.replace("{", "").replace("}", "").replace("\"", "");
                String[] pairs = body.split(",");
                for (String pair : pairs)
                {
                    String[] keyValue = pair.split(":");
                    if (keyValue.length == 2)
                    {
                        params.put(keyValue[0].trim(), keyValue[1].trim());
                    }
                }
            }
            //URL-encoded
            else
            {
                String[] pairs = body.split("&");
                for (String pair : pairs)
                {
                    String[] keyValue = pair.split("=");
                    if (keyValue.length == 2)
                    {
                        params.put(keyValue[0], keyValue[1]);
                    }
                }
            }
        }
        return params;
    }


}