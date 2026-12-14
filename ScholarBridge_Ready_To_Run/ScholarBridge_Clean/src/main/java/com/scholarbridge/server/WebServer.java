package com.scholarbridge.server;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import com.scholarbridge.dao.ScholarshipDAO;
import com.scholarbridge.model.Scholarship;
import com.scholarbridge.model.Student;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.Reader;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.util.Map;
import java.util.concurrent.Executors;

/** Serves the static website and its small local JSON endpoints. */
public class WebServer {
    private final ScholarshipDAO dao = new ScholarshipDAO();
    private final Gson gson = new Gson();
    private final Path webRoot = Paths.get("src/main/resources/static").toAbsolutePath().normalize();

    public void start(int port) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/api/", this::handleApi);
        server.createContext("/", this::serveFile);
        // A fixed worker pool handles simultaneous browser requests using real Java threads.
        server.setExecutor(Executors.newFixedThreadPool(6));
        server.start();
        System.out.println("ScholarBridge is running: http://localhost:" + port);
        System.out.println("Press Ctrl+C to stop the server.");
    }

    private void handleApi(HttpExchange ex) throws IOException {
        ex.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        ex.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
        ex.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, DELETE, OPTIONS");
        if ("OPTIONS".equalsIgnoreCase(ex.getRequestMethod())) {
            ex.sendResponseHeaders(204, -1);
            ex.close();
            return;
        }
        String path = ex.getRequestURI().getPath();
        String method = ex.getRequestMethod();
        try {
            if (path.equals("/api/health") && method.equals("GET")) {
                sendJson(ex, 200, Map.of("ok", true)); return;
            }
            if (path.equals("/api/scholarships") && method.equals("GET")) {
                String q = query(ex, "q");
                sendJson(ex, 200, q.isBlank() ? dao.all() : dao.search(q)); return;
            }
            if (path.equals("/api/eligible") && method.equals("POST")) {
                Map<String, Object> body = readBody(ex);
                Student student = new Student(text(body, "name"), text(body, "email"),
                        text(body, "course"), number(body, "marks"), number(body, "income"));
                if (student.getMarks() < 0 || student.getMarks() > 100 || student.getAnnualIncome() < 0
                        || student.getCourse().isBlank()) {
                    sendJson(ex, 400, Map.of("error", "Enter a valid course, marks (0-100), and family income.")); return;
                }
                sendJson(ex, 200, dao.eligible(student)); return;
            }
            if (path.equals("/api/saved") && method.equals("GET")) {
                sendJson(ex, 200, dao.saved(query(ex, "email"))); return;
            }
            if (path.equals("/api/saved") && method.equals("POST")) {
                Map<String, Object> b = readBody(ex);
                sendJson(ex, 200, Map.of("saved", dao.save(text(b, "email"), (int) number(b, "id")))); return;
            }
            if (path.equals("/api/saved") && method.equals("DELETE")) {
                sendJson(ex, 200, Map.of("removed", dao.unsave(query(ex, "email"),
                        Integer.parseInt(query(ex, "id"))))); return;
            }
            if (path.equals("/api/admin/login") && method.equals("POST")) {
                boolean valid = "2468".equals(text(readBody(ex), "pin"));
                sendJson(ex, 200, Map.of("success", valid)); return;
            }
            if (path.equals("/api/admin/scholarships") && method.equals("POST")) {
                Map<String, Object> b = readBody(ex);
                Scholarship s = new Scholarship(0, text(b, "name"), text(b, "provider"),
                        number(b, "minimumMarks"), number(b, "maximumIncome"), text(b, "eligibleCourse"),
                        number(b, "amount"), text(b, "deadline"));
                if (s.getName().isBlank() || s.getProvider().isBlank() || s.getEligibleCourse().isBlank()) {
                    sendJson(ex, 400, Map.of("error", "Name, provider and course are required.")); return;
                }
                sendJson(ex, 200, Map.of("created", dao.add(s))); return;
            }
            if (path.startsWith("/api/admin/scholarships/") && method.equals("DELETE")) {
                int id = Integer.parseInt(path.substring(path.lastIndexOf('/') + 1));
                sendJson(ex, 200, Map.of("deleted", dao.delete(id))); return;
            }
            sendJson(ex, 404, Map.of("error", "Endpoint not found"));
        } catch (SQLException e) {
            e.printStackTrace();
            sendJson(ex, 500, Map.of("error", "Database error: " + safeMessage(e)));
        } catch (JsonSyntaxException | IllegalArgumentException e) {
            sendJson(ex, 400, Map.of("error", "Invalid request: " + safeMessage(e)));
        } catch (Exception e) {
            e.printStackTrace();
            sendJson(ex, 500, Map.of("error", "Server error: " + safeMessage(e)));
        } finally {
            ex.close();
        }
    }

    private Map<String, Object> readBody(HttpExchange ex) throws IOException {
        try (Reader reader = new InputStreamReader(ex.getRequestBody(), StandardCharsets.UTF_8)) {
            Map<String, Object> map = gson.fromJson(reader, Map.class);
            if (map == null) throw new IllegalArgumentException("Request body is empty");
            return map;
        }
    }

    private String text(Map<String, Object> map, String key) {
        Object value = map.get(key);
        return value == null ? "" : String.valueOf(value).trim();
    }

    private double number(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value instanceof Number n) return n.doubleValue();
        if (value == null || String.valueOf(value).isBlank()) throw new IllegalArgumentException("Missing number: " + key);
        return Double.parseDouble(String.valueOf(value));
    }

    private String query(HttpExchange ex, String key) {
        String raw = ex.getRequestURI().getRawQuery();
        if (raw == null) return "";
        for (String pair : raw.split("&")) {
            String[] parts = pair.split("=", 2);
            if (parts.length == 2 && URLDecoder.decode(parts[0], StandardCharsets.UTF_8).equals(key))
                return URLDecoder.decode(parts[1], StandardCharsets.UTF_8);
        }
        return "";
    }

    private String safeMessage(Exception e) {
        return e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
    }

    private void sendJson(HttpExchange ex, int status, Object data) throws IOException {
        byte[] bytes = gson.toJson(data).getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = ex.getResponseBody()) { out.write(bytes); }
    }

    private void serveFile(HttpExchange ex) throws IOException {
        String requestPath = ex.getRequestURI().getPath();
        if (requestPath.equals("/")) requestPath = "/index.html";
        Path file = webRoot.resolve(requestPath.substring(1)).normalize();
        if (!file.startsWith(webRoot) || !Files.isRegularFile(file)) {
            byte[] notFound = "Not found".getBytes(StandardCharsets.UTF_8);
            ex.sendResponseHeaders(404, notFound.length);
            try (OutputStream out = ex.getResponseBody()) { out.write(notFound); }
            return;
        }
        String type = "application/octet-stream";
        if (requestPath.endsWith(".html")) type = "text/html";
        else if (requestPath.endsWith(".css")) type = "text/css";
        else if (requestPath.endsWith(".js")) type = "application/javascript";
        else if (requestPath.endsWith(".svg")) type = "image/svg+xml";
        byte[] bytes = Files.readAllBytes(file);
        ex.getResponseHeaders().set("Content-Type", type + "; charset=utf-8");
        ex.sendResponseHeaders(200, bytes.length);
        try (OutputStream out = ex.getResponseBody()) { out.write(bytes); }
        finally { ex.close(); }
    }
}
