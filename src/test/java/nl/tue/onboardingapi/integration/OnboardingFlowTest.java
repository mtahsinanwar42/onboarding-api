package nl.tue.onboardingapi.integration;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

import io.restassured.http.ContentType;
import java.util.List;
import java.util.Map;
import nl.tue.onboardingapi.domain.entity.User;
import nl.tue.onboardingapi.domain.enums.Role;
import nl.tue.onboardingapi.repository.UserRepository;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;

@TestMethodOrder(OrderAnnotation.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class OnboardingFlowTest extends BaseIntegrationTest {

    private static final String CUSTOMER_EMAIL = "alice@example.com";
    private static final String CUSTOMER_PASSWORD = "Password123!";
    private static final String ADMIN_EMAIL = "admin@bank.nl";
    private static final String ADMIN_PASSWORD = "Admin123!";

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String customerToken;
    private String adminToken;
    private Long customerId;
    private Long adminCustomerId;

    @BeforeAll
    void seedAdminUser() {
        if (userRepository.findByEmailIgnoreCase(ADMIN_EMAIL).isPresent()) {
            return;
        }

        User admin = new User();
        admin.setEmail(ADMIN_EMAIL);
        admin.setPasswordHash(passwordEncoder.encode(ADMIN_PASSWORD));
        admin.setEnabled(true);
        admin.setRoles(List.of(Role.ADMIN));
        userRepository.save(admin);
    }

    @Test
    @Order(1)
    void registerAndLoginCustomer() {
        given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "email", CUSTOMER_EMAIL,
                        "password", CUSTOMER_PASSWORD))
                .when()
                .post("/api/auth/register")
                .then()
                .statusCode(201)
                .body("token", notNullValue())
                .body("email", equalTo(CUSTOMER_EMAIL))
                .body("roles[0]", equalTo("CUSTOMER"));

        customerToken = loginAndGetToken(CUSTOMER_EMAIL, CUSTOMER_PASSWORD);
        adminToken = loginAndGetToken(ADMIN_EMAIL, ADMIN_PASSWORD);
    }

    @Test
    @Order(2)
    void customerCreatesOnboardingProfile() {
        Number createdCustomerId = given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + customerToken)
                .body(Map.of(
                        "firstName", "Alice",
                        "lastName", "Smith",
                        "dateOfBirth", "1990-05-15",
                        "phone", "+31612345678",
                        "nationality", "Dutch"))
                .when()
                .post("/api/me/onboarding")
                .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("onboardingStatus", equalTo("STARTED"))
                .extract()
                .path("id");
        customerId = createdCustomerId.longValue();
    }

    @Test
    @Order(3)
    void customerSubmitsKyc() {
        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + customerToken)
                .body(Map.of(
                        "documentType", "PASSPORT",
                        "documentNo", "NL1234567",
                        "issuingCountry", "Netherlands",
                        "expiryDate", "2030-12-31"))
                .when()
                .post("/api/me/onboarding/kyc")
                .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("documentType", equalTo("PASSPORT"));
    }

    @Test
    @Order(4)
    void customerCannotCreateAccountBeforeCompleted() {
        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + customerToken)
                .body(Map.of("accountType", "SAVINGS"))
                .when()
                .post("/api/me/accounts")
                .then()
                .statusCode(409)
                .body("code", equalTo("CONFLICT"));
    }

    @Test
    @Order(5)
    void adminCannotSubmitOwnKyc() {
        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + adminToken)
                .body(Map.of(
                        "documentType", "PASSPORT",
                        "documentNo", "ADM123456",
                        "issuingCountry", "Netherlands",
                        "expiryDate", "2030-12-31"))
                .when()
                .post("/api/me/onboarding/kyc")
                .then()
                .statusCode(403);
    }

    @Test
    @Order(6)
    void adminUpdatesStatusToCompleted() {
        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + adminToken)
                .body(Map.of(
                        "status", "COMPLETED",
                        "reason", "KYC verified successfully"))
                .when()
                .put("/api/customers/{customerId}/status", customerId)
                .then()
                .statusCode(200)
                .body("onboardingStatus", equalTo("COMPLETED"));
    }

    @Test
    @Order(7)
    void customerCreatesAccountAfterCompleted() {
        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + customerToken)
                .body(Map.of("accountType", "CURRENT"))
                .when()
                .post("/api/me/accounts")
                .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("accountType", equalTo("CURRENT"))
                .body("iban", notNullValue());
    }

    @Test
    @Order(8)
    void customerCannotAccessAdminEndpoints() {
        given()
                .header("Authorization", "Bearer " + customerToken)
                .when()
                .get("/api/customers")
                .then()
                .statusCode(403);
    }

    @Test
    @Order(9)
    void adminCanAccessActuatorEndpoints() {
        given()
                .header("Authorization", "Bearer " + adminToken)
                .when()
                .get("/actuator/health")
                .then()
                .statusCode(200);

        given()
                .header("Authorization", "Bearer " + adminToken)
                .when()
                .get("/actuator/info")
                .then()
                .statusCode(200);
    }

    @Test
    @Order(10)
    void adminCannotUpdateOwnCustomerStatus() {
        Number createdAdminCustomerId = given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + adminToken)
                .body(Map.of(
                        "userEmail", ADMIN_EMAIL,
                        "customer", Map.of(
                                "firstName", "Admin",
                                "lastName", "User",
                                "dateOfBirth", "1988-01-01",
                                "phone", "+31699990000",
                                "nationality", "Dutch")))
                .when()
                .post("/api/customers")
                .then()
                .statusCode(201)
                .extract()
                .path("id");
        adminCustomerId = createdAdminCustomerId.longValue();

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + adminToken)
                .body(Map.of(
                        "status", "KYC_PENDING",
                        "reason", "Self approval should be blocked"))
                .when()
                .put("/api/customers/{customerId}/status", adminCustomerId)
                .then()
                .statusCode(403)
                .body("code", equalTo("FORBIDDEN"));
    }

    private String loginAndGetToken(String email, String password) {
        return given()
                .contentType(ContentType.JSON)
                .body(Map.of("email", email, "password", password))
                .when()
                .post("/api/auth/login")
                .then()
                .statusCode(200)
                .extract()
                .path("token");
    }
}
