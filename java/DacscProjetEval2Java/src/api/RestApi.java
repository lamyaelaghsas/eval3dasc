package api;

import com.sun.net.httpserver.*;
import java.io.*;
import java.net.*;
import configuration.ReadConfiguration;

public class RestApi
{
    public static void main(String[] args) throws IOException
    {
        ReadConfiguration.load("src/config.properties");
        int port = ReadConfiguration.getInt("PORT_API");

        System.out.println("API Rest demarree...");
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/api/specialties", new SpecialtyHandler());
        server.createContext("/api/doctors", new DoctorHandler());
        server.createContext("/api/patients", new PatientHandler());
        server.createContext("/api/consultations", new ConsultationHandler());
        server.start();
    }
}

