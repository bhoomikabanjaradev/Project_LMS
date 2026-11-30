package com.college.ui;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class ApiClient {

    private static final String BASE_URL = "http://localhost:8080/api";
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private String bearerToken;
    private String currentRole;
    private String currentDisplayName;

    public String getCurrentRole() { return currentRole; }
    public String getCurrentDisplayName() { return currentDisplayName; }
    public void login(String username, String password) throws IOException, InterruptedException {
        String json = objectMapper.createObjectNode().put("username", username).put("password", password).toString();
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(BASE_URL + "/auth/login"))
                .header("Content-Type", "application/json").timeout(Duration.ofSeconds(10))
                .POST(HttpRequest.BodyPublishers.ofString(json)).build();
        JsonNode result = objectMapper.readTree(send(request));
        bearerToken = result.path("token").asText();
        currentRole = result.path("role").asText();
        currentDisplayName = result.path("displayName").asText();
        if (bearerToken.isBlank()) throw new IOException("Login did not return a session token.");
    }
    public void logout() {
        if (bearerToken != null) {
            try {
                HttpRequest request = authorizedRequest().uri(URI.create(BASE_URL + "/auth/logout"))
                        .timeout(Duration.ofSeconds(5)).POST(HttpRequest.BodyPublishers.noBody()).build();
                send(request);
            } catch (Exception ignored) { /* Local credentials are cleared even if the server is unavailable. */ }
        }
        bearerToken = null; currentRole = null; currentDisplayName = null;
    }

    public void createAccount(String username, String displayName, String email, String role, String temporaryPassword)
            throws IOException, InterruptedException {
        String json = objectMapper.createObjectNode().put("username", username).put("displayName", displayName)
                .put("email", email).put("role", role).put("temporaryPassword", temporaryPassword).toString();
        HttpRequest request = authorizedRequest().uri(URI.create(BASE_URL + "/auth/accounts"))
                .header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(json)).build();
        send(request);
    }

    public void changePassword(String currentPassword, String newPassword) throws IOException, InterruptedException {
        String json = objectMapper.createObjectNode().put("currentPassword", currentPassword).put("newPassword", newPassword).toString();
        HttpRequest request = authorizedRequest().uri(URI.create(BASE_URL + "/auth/change-password"))
                .header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(json)).build();
        send(request);
    }


    public ApiClient() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
        this.objectMapper = new ObjectMapper();
    }

    public List<BookDto> getBooks() throws IOException, InterruptedException {
        return getBooks("");
    }

    public List<BookDto> getBooks(String title)
            throws IOException, InterruptedException {
        String query = title == null || title.isBlank()
                ? ""
                : "?title=" + URLEncoder.encode(title, StandardCharsets.UTF_8);

        HttpRequest request = authorizedRequest()
                .uri(URI.create(BASE_URL + "/books" + query))
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();

        String response = send(request);
        return objectMapper.readValue(
                response,
                new TypeReference<List<BookDto>>() { }
        );
    }

    public BookDto addBook(
            String id, String title, String author,
            String category, int totalCopies)
            throws IOException, InterruptedException {
        return sendBook("POST", "/books", id, title, author, category, totalCopies);
    }

    public BookDto updateBook(
            String id, String title, String author,
            String category, int totalCopies)
            throws IOException, InterruptedException {
        return sendBook("PUT", "/books/" + encodePath(id),
                id, title, author, category, totalCopies);
    }

    private BookDto sendBook(
            String method, String path, String id, String title,
            String author, String category, int totalCopies)
            throws IOException, InterruptedException {

        String json = objectMapper.createObjectNode()
                .put("bookId", id)
                .put("title", title)
                .put("author", author)
                .put("category", category)
                .put("totalCopies", totalCopies)
                .toString();

        HttpRequest request = authorizedRequest()
                .uri(URI.create(BASE_URL + path))
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(10))
                .method(method, HttpRequest.BodyPublishers.ofString(json))
                .build();

        return objectMapper.readValue(send(request), BookDto.class);
    }

    public void deleteBook(String id) throws IOException, InterruptedException {
        HttpRequest request = authorizedRequest()
                .uri(URI.create(BASE_URL + "/books/" + encodePath(id)))
                .timeout(Duration.ofSeconds(10))
                .DELETE()
                .build();
        send(request);
    }

    public BookDto issueBook(String id) throws IOException, InterruptedException {
        return postAction(id, "issue");
    }

    public BookDto returnBook(String id) throws IOException, InterruptedException {
        return postAction(id, "return");
    }

    private BookDto postAction(String id, String action)
            throws IOException, InterruptedException {
        HttpRequest request = authorizedRequest()
                .uri(URI.create(BASE_URL + "/books/" + encodePath(id) + "/" + action))
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(10))
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();
        return objectMapper.readValue(send(request), BookDto.class);
    }


    public List<StudentDto> getStudents() throws IOException, InterruptedException {
        return getList("/students", new TypeReference<List<StudentDto>>() { });
    }

    public List<TeacherDto> getTeachers() throws IOException, InterruptedException {
        return getList("/teachers", new TypeReference<List<TeacherDto>>() { });
    }

    private <T> List<T> getList(String path, TypeReference<List<T>> type)
            throws IOException, InterruptedException {
        HttpRequest request = authorizedRequest()
                .uri(URI.create(BASE_URL + path))
                .timeout(Duration.ofSeconds(10))
                .GET().build();
        return objectMapper.readValue(send(request), type);
    }

    public StudentDto saveStudent(StudentDto dto, boolean update)
            throws IOException, InterruptedException {
        String path = "/students" + (update ? "/" + encodePath(dto.studentId) : "");
        HttpRequest request = authorizedRequest()
                .uri(URI.create(BASE_URL + path))
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(10))
                .method(update ? "PUT" : "POST",
                        HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(dto)))
                .build();
        return objectMapper.readValue(send(request), StudentDto.class);
    }

    public TeacherDto saveTeacher(TeacherDto dto, boolean update)
            throws IOException, InterruptedException {
        String path = "/teachers" + (update ? "/" + encodePath(dto.teacherId) : "");
        HttpRequest request = authorizedRequest()
                .uri(URI.create(BASE_URL + path))
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(10))
                .method(update ? "PUT" : "POST",
                        HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(dto)))
                .build();
        return objectMapper.readValue(send(request), TeacherDto.class);
    }

    public void deleteStudent(String id) throws IOException, InterruptedException {
        deleteResource("/students/" + encodePath(id));
    }

    public void deleteTeacher(String id) throws IOException, InterruptedException {
        deleteResource("/teachers/" + encodePath(id));
    }

    private void deleteResource(String path) throws IOException, InterruptedException {
        HttpRequest request = authorizedRequest()
                .uri(URI.create(BASE_URL + path))
                .timeout(Duration.ofSeconds(10))
                .DELETE().build();
        send(request);
    }


    private HttpRequest.Builder authorizedRequest() {
        HttpRequest.Builder builder = HttpRequest.newBuilder();
        if (bearerToken != null) builder.header("Authorization", "Bearer " + bearerToken);
        return builder;
    }

    private String send(HttpRequest request)
            throws IOException, InterruptedException {
        HttpResponse<String> response = httpClient.send(
                request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            String message = "Request failed (" + response.statusCode() + ")";
            try {
                JsonNode node = objectMapper.readTree(response.body());
                if (node.hasNonNull("message")) {
                    message = node.get("message").asText();
                }
            } catch (Exception ignored) {
                if (!response.body().isBlank()) {
                    message = response.body();
                }
            }
            throw new IOException(message);
        }
        return response.body();
    }

    private String encodePath(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8)
                .replace("+", "%20");
    }
}
