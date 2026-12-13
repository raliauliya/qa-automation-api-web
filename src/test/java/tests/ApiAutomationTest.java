package tests;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import okhttp3.Response;
import org.junit.jupiter.api.*;
import requests.ApiClient;
import utilities.ConfigReader;
import utilities.ExtentReportManager;
import utilities.JsonReader;

import java.io.IOException;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ApiAutomationTest {

    private static ApiClient apiClient;
    private static ExtentReports extent;
    private ExtentTest test;
    private static String authToken;
    private static String generatedEmail;
    private static final String GENERATED_PASSWORD = "Password123!";
    private static String studentId;

    @BeforeAll
    static void setupAll() {
        apiClient = new ApiClient();
        extent = ExtentReportManager.getInstance();
        int randomNum = 10000 + new Random().nextInt(90000);
        generatedEmail = "putri.qa" + randomNum + "@gmail.com";
    }

    @AfterAll
    static void tearDownAll() {
        extent.flush();
    }

    // =========================================================================
    // POSITIVE TEST 1: Register & Login untuk Mendapatkan Bearer Token
    // =========================================================================
    @Test
    @Order(1)
    @DisplayName("TC01 - [Positive] Register & Login User")
    void testRegisterAndLogin() throws IOException {
        test = extent.createTest("TC01 - [Positive] Register & Login User");

        // 1. Register akun baru dengan email unik
        JsonObject registerPayload = new JsonObject();
        registerPayload.addProperty("nama", "Putri Auliya");
        registerPayload.addProperty("email", generatedEmail);
        registerPayload.addProperty("password", GENERATED_PASSWORD);

        Response regResponse = apiClient.post(ConfigReader.get("register.endpoint"), registerPayload.toString());
        String regBody = regResponse.body() != null ? regResponse.body().string() : "";
        test.info("Register Response (" + regResponse.code() + "): " + regBody);

        // 2. Login menggunakan akun yang baru dibuat
        JsonObject loginPayload = new JsonObject();
        loginPayload.addProperty("email", generatedEmail);
        loginPayload.addProperty("password", GENERATED_PASSWORD);

        Response loginResponse = apiClient.post(ConfigReader.get("login.endpoint"), loginPayload.toString());
        String loginBody = loginResponse.body() != null ? loginResponse.body().string() : "";
        test.info("Login Response (" + loginResponse.code() + "): " + loginBody);

        assertEquals(200, loginResponse.code(), "Login gagal: " + loginBody);
        JsonObject json = JsonParser.parseString(loginBody).getAsJsonObject();

        if (json.has("token")) {
            authToken = json.get("token").getAsString();
        } else if (json.has("data") && json.getAsJsonObject("data").has("token")) {
            authToken = json.getAsJsonObject("data").get("token").getAsString();
        }

        assertNotNull(authToken, "Token tidak ditemukan pada response login");
        apiClient.setBearerToken(authToken);
        test.pass("Berhasil register dan login dengan email: " + generatedEmail);
    }

    // =========================================================================
    // POSITIVE TEST 2: Get All Siswa
    // =========================================================================
    @Test
    @Order(2)
    @DisplayName("TC02 - [Positive] Get All Siswa")
    void testGetAllSiswa() throws IOException {
        test = extent.createTest("TC02 - [Positive] Get All Siswa");

        apiClient.setBearerToken(authToken);
        Response response = apiClient.get("/api/siswa");
        String responseBody = response.body() != null ? response.body().string() : "";

        test.info("Status Code: " + response.code());
        test.info("Response Body: " + responseBody);

        assertEquals(200, response.code(), "Status code harus 200 OK");
        JsonObject json = JsonParser.parseString(responseBody).getAsJsonObject();
        assertTrue(json.get("success").getAsBoolean(), "Field 'success' harus true");
        assertTrue(json.has("data"), "Response harus mengandung key 'data'");

        test.pass("Berhasil mengambil seluruh data siswa.");
    }

    // =========================================================================
    // POSITIVE TEST 3: Create Siswa (dengan NIS Random)
    // =========================================================================
    @Test
    @Order(3)
    @DisplayName("TC03 - [Positive] Create New Siswa")
    void testCreateSiswa() throws IOException {
        test = extent.createTest("TC03 - [Positive] Create New Siswa");

        apiClient.setBearerToken(authToken);
        JsonObject payload = JsonReader.getTestData("validStudent").deepCopy();
        String randomNis = String.valueOf(1000000000L + new Random().nextInt(900000000));
        payload.addProperty("nis", randomNis);

        Response response = apiClient.post("/api/siswa", payload.toString());
        String responseBody = response.body() != null ? response.body().string() : "";

        test.info("Request Payload: " + payload);
        test.info("Status Code: " + response.code());
        test.info("Response Body: " + responseBody);

        assertTrue(response.code() == 200 || response.code() == 201, "Status code harus 200 atau 201");
        JsonObject json = JsonParser.parseString(responseBody).getAsJsonObject();
        assertTrue(json.get("success").getAsBoolean(), "Field 'success' harus true");

        if (json.has("data") && json.getAsJsonObject("data").has("id")) {
            studentId = json.getAsJsonObject("data").get("id").getAsString();
        }

        test.pass("Berhasil membuat siswa baru dengan ID: " + studentId);
    }

    // =========================================================================
    // POSITIVE TEST 4: Get Siswa by ID
    // =========================================================================
    @Test
    @Order(4)
    @DisplayName("TC04 - [Positive] Get Siswa by ID")
    void testGetSiswaById() throws IOException {
        test = extent.createTest("TC04 - [Positive] Get Siswa by ID");

        apiClient.setBearerToken(authToken);
        Response response = apiClient.get("/api/siswa/" + studentId);
        String responseBody = response.body() != null ? response.body().string() : "";

        test.info("Status Code: " + response.code());
        test.info("Response Body: " + responseBody);

        assertEquals(200, response.code(), "Status code harus 200 OK");
        JsonObject json = JsonParser.parseString(responseBody).getAsJsonObject();
        assertTrue(json.get("success").getAsBoolean(), "Field 'success' harus true");

        test.pass("Berhasil mengambil detail siswa berdasarkan ID.");
    }

    // =========================================================================
    // POSITIVE TEST 5: Delete Siswa by ID
    // =========================================================================
    @Test
    @Order(5)
    @DisplayName("TC05 - [Positive] Delete Siswa by ID")
    void testDeleteSiswa() throws IOException {
        test = extent.createTest("TC05 - [Positive] Delete Siswa by ID");

        apiClient.setBearerToken(authToken);
        Response response = apiClient.delete("/api/siswa/" + studentId);
        String responseBody = response.body() != null ? response.body().string() : "";

        test.info("Status Code: " + response.code());
        test.info("Response Body: " + responseBody);

        assertEquals(200, response.code(), "Status code harus 200 OK");
        JsonObject json = JsonParser.parseString(responseBody).getAsJsonObject();
        assertTrue(json.get("success").getAsBoolean(), "Field 'success' harus true");

        test.pass("Berhasil menghapus data siswa.");
    }

    // =========================================================================
    // NEGATIVE TEST 1: Get All Siswa Tanpa Token (Unauthorized)
    // =========================================================================
    @Test
    @Order(6)
    @DisplayName("TC06 - [Negative] Get Siswa Without Bearer Token")
    void testGetSiswaWithoutToken() throws IOException {
        test = extent.createTest("TC06 - [Negative] Get Siswa Without Bearer Token");

        apiClient.setBearerToken("");
        Response response = apiClient.get("/api/siswa");
        String responseBody = response.body() != null ? response.body().string() : "";

        test.info("Status Code: " + response.code());
        test.info("Response Body: " + responseBody);

        assertTrue(response.code() == 401 || response.code() == 403,
                "Status code harus 401 atau 403 saat akses tanpa token");
        assertFalse(responseBody.isEmpty(), "Response error payload tidak boleh kosong");

        test.pass("API berhasil menolak request tanpa token dengan status " + response.code());
    }
}