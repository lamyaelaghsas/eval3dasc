package api;

import com.sun.net.httpserver.*;
import model.dao.ConsultationDAO;
import model.dao.DoctorDAO;
import model.dao.SpecialtyDAO;
import model.entity.Consultation;
import model.entity.Doctor;
import model.entity.Specialty;
import model.viewmodel.ConsultationSearchVM;
import model.viewmodel.DoctorSearchVM;
import model.viewmodel.SpecialtySearchVM;

import java.io.*;
import java.net.URLDecoder;
import java.sql.Date;
import java.util.*;

public class ConsultationHandler implements HttpHandler
{
    @Override
    public void handle(HttpExchange exchange) throws IOException
    {
        String requestMethod = exchange.getRequestMethod();

        if (requestMethod.equalsIgnoreCase("GET"))
        {
            handleGet(exchange);
        }
        else if (requestMethod.equalsIgnoreCase("PUT"))
        {
            handlePut(exchange);
        }
        else if (requestMethod.equalsIgnoreCase("DELETE"))
        {
            handleDelete(exchange);
        }
        else
        {
            sendResponse(exchange, 405, "Methode non autorisee");
        }
    }


    private void handleGet(HttpExchange exchange) throws IOException
    {
        System.out.println("--- Requete GET recue (liste des consultations) ---");

        Map<String, String> queryParams = parseQueryParams(exchange.getRequestURI().getQuery());
        ConsultationDAO dao = ConsultationDAO.getInstance();
        ArrayList<Consultation> consultations;

        // CAS 1 : Si patientId est précisé, on retourne alors les consultations réservées par le patient
        if (queryParams.containsKey("patientId"))
        {
            String patientIdStr = queryParams.get("patientId");
            System.out.println("Recherche par patientId : " + patientIdStr);

            ConsultationSearchVM searchVM = new ConsultationSearchVM();
            searchVM.setPatientId(Integer.parseInt(patientIdStr));

            consultations = dao.load(searchVM);
        }
        // CAS 2 : Liste des consultations non encore réservées et répondant aux critères.
        else
        {
            ConsultationSearchVM searchVM = new ConsultationSearchVM();

            if (queryParams.containsKey("date"))
            {
                String dateStr = queryParams.get("date");
                System.out.println("Recherche par date : " + dateStr);
                Date date = Date.valueOf(dateStr);
                searchVM.setDateMin(date);
                searchVM.setDateMax(date);
            }

            if (queryParams.containsKey("doctor"))
            {
                String doctorName = queryParams.get("doctor");
                System.out.println("Recherche par medecin : " + doctorName);

                DoctorDAO doctorDAO = DoctorDAO.getInstance();
                DoctorSearchVM dsvm = new DoctorSearchVM();
                dsvm.setLastName(doctorName);
                ArrayList<Doctor> doctors = doctorDAO.load(dsvm);

                if (!doctors.isEmpty())
                {
                    searchVM.setDoctorId(doctors.get(0).getId());
                    System.out.println("  -> DoctorId trouve : " + doctors.get(0).getId());
                }
                else
                {
                    System.out.println("  -> Aucun medecin trouve avec ce nom");
                }
            }

            if (queryParams.containsKey("specialty"))
            {
                String specialtyName = queryParams.get("specialty");
                System.out.println("Recherche par specialite : " + specialtyName);

                SpecialtyDAO specialtyDAO = SpecialtyDAO.getInstance();
                SpecialtySearchVM ssvm = new SpecialtySearchVM();
                ssvm.setName(specialtyName);
                ArrayList<Specialty> specialties = specialtyDAO.load(ssvm);

                if (!specialties.isEmpty())
                {
                    searchVM.setSpecialtyId(specialties.get(0).getId());
                    System.out.println("  -> SpecialtyId trouve : " + specialties.get(0).getId());
                }
                else
                {
                    System.out.println("  -> Aucune specialite trouvee avec ce nom");
                }
            }
            consultations = dao.load(searchVM);

            // consultations disponibles
            ArrayList<Consultation> available = new ArrayList<>();

            for (Consultation c : consultations)
            {
                if (c.getPatientId() == null || c.getPatientId() == 0 || c.getReason() == null || c.getReason().isEmpty())
                {
                    available.add(c);
                }
            }
            consultations = available;
            System.out.println("Filtrage : " + consultations.size() + " consultations disponibles");
        }

        // Récupérer la liste des tâches au format JSON
        String jsonResponse = convertConsultationsToJson(consultations);
        sendResponse(exchange, 200, jsonResponse);
    }


    private void handlePut(HttpExchange exchange) throws IOException
    {
        System.out.println("--- Requête PUT reçue (mise a jour) ---");
        // Mettre à jour une consultation existante
        Map<String, String> queryParams = parseQueryParams(exchange.getRequestURI().getQuery());
        if (queryParams.containsKey("id"))
        {
            int consultationId = Integer.parseInt(queryParams.get("id"));
            System.out.println("Mise a jour consultation id=" + consultationId);
            String requestBody = readRequestBody(exchange);
            System.out.println("requestBody = " + requestBody);

            Map<String, String> params = parseBodyParams(requestBody);
            String patientIdStr = params.get("patientId");
            String reason = params.get("reason");
            if (patientIdStr == null || reason == null) {
                sendResponse(exchange, 400, "{\"error\": \"PatientId et reason requis\"}");
                return;
            }

            ConsultationDAO dao = ConsultationDAO.getInstance();
            ConsultationSearchVM searchVM = new ConsultationSearchVM();
            searchVM.setId(consultationId);
            ArrayList<Consultation> consultations = dao.load(searchVM);
            if (consultations.isEmpty()) {
                sendResponse(exchange, 404, "{\"error\": \"Consultation non trouvee\"}");
                return;
            }

            Consultation c = consultations.get(0);
            if (c.getPatientId() != null && c.getPatientId() != 0) {
                sendResponse(exchange, 409, "{\"error\": \"Consultation deja reservee\"}");
                return;
            }
            c.setPatientId(Integer.parseInt(patientIdStr));
            c.setReason(reason);
            dao.save(c);

            String response = "{\"success\": true, \"message\": \"Consultation reservee avec succes\"}";
            sendResponse(exchange, 200, response);
        }
    }


    private void handleDelete(HttpExchange exchange) throws IOException
    {
        System.out.println("--- Requête DELETE reçue (suppression) ---");

        // Supprimer une  consultation
        Map<String, String> queryParams = parseQueryParams(exchange.getRequestURI().getQuery());
        if (queryParams.containsKey("id"))
        {
            int consultationId = Integer.parseInt(queryParams.get("id"));
            System.out.println("Suppression consultation id=" + consultationId);

            ConsultationDAO dao = ConsultationDAO.getInstance();
            ConsultationSearchVM searchVM = new ConsultationSearchVM();
            searchVM.setId(consultationId);
            ArrayList<Consultation> consultations = dao.load(searchVM);
            if (consultations.isEmpty()) {
                sendResponse(exchange, 404, "{\"error\": \"Consultation non trouvee\"}");
                return;
            }

            Consultation c = consultations.get(0);
            c.setPatientId(null);
            c.setReason(null);
            dao.save(c);

            String response = "{\"success\": true, \"message\": \"Consultation supprimee avec succes\"}";
            sendResponse(exchange, 200, response);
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

    private String convertConsultationsToJson(ArrayList<Consultation> consultations)
    {
        // Convertir la liste des tâches en format JSON
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < consultations.size(); i++)
        {
            Consultation c = consultations.get(i);
            json.append("{");
            json.append("\"id\": ").append(c.getId()).append(",");
            json.append("\"doctorId\": ").append(c.getDoctorId()).append(",");
            json.append("\"patientId\": ").append(c.getPatientId()).append(",");
            json.append("\"date\": \"").append(c.getDate()).append("\",");
            json.append("\"hour\": \"").append(c.getTime()).append("\",");
            json.append("\"reason\": \"").append(c.getReason() != null ? c.getReason() : "").append("\",");
            json.append("\"doctorLastName\": \"").append(c.getDoctorLastName() != null ? c.getDoctorLastName() : "").append("\",");
            json.append("\"doctorFirstName\": \"").append(c.getDoctorFirstName() != null ? c.getDoctorFirstName() : "").append("\",");
            json.append("\"specialtyName\": \"").append(c.getSpecialtyName() != null ? c.getSpecialtyName() : "").append("\"");
            json.append("}");
            if (i < consultations.size() - 1) json.append(",");
        }
        json.append("]");
        return json.toString();
    }

}