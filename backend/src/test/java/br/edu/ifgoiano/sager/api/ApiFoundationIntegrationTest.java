package br.edu.ifgoiano.sager.api;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;
import java.util.List;
import java.util.UUID;

import br.edu.ifgoiano.sager.auth.LocalAccountProvisioningService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.testcontainers.postgresql.PostgreSQLContainer;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("local")
@Import(ApiFoundationIntegrationTest.FailureConfiguration.class)
class ApiFoundationIntegrationTest {
    private static final String PASSWORD = "Senha sintética 123!";
    private static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:17.11");

    static {
        POSTGRES.start();
    }

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @Autowired
    private LocalAccountProvisioningService provisioning;
    @Autowired
    private JdbcTemplate jdbc;
    @Autowired
    private ObjectMapper json;
    @LocalServerPort
    private int port;

    @BeforeEach
    void cleanAccounts() {
        jdbc.update("DELETE FROM spring_session");
        jdbc.update("DELETE FROM sager_local_account");
    }

    @Test
    void securityAndValidationErrorsUseSafeJsonWithServerCorrelation() throws Exception {
        try (HttpClient anonymous = browser()) {
            assertError(get(anonymous, "/api/v1/auth/me"), 401, "unauthorized");
            assertInvalidCredentials(login(anonymous, "missing@example.test", "incorrect", csrf(anonymous)));
        }
        account("gestor");
        try (HttpClient wrongPassword = browser()) {
            assertInvalidCredentials(login(wrongPassword, "gestor@example.test", "incorrect", csrf(wrongPassword)));
        }
        try (HttpClient client = browser()) {
            assertThat(login(client, "gestor@example.test", PASSWORD, csrf(client)).statusCode())
                    .isEqualTo(204);
            assertError(post(client, "/api/v1/residentes", "{}", null), 403, "csrf_invalid");
            assertError(post(client, "/api/v1/residentes", "{}", csrf(client)), 400, "invalid_input");
            assertError(get(client, "/api/v1/residentes/not-a-uuid"), 400, "invalid_input");
            assertError(get(client, "/api/v1/residentes/" + UUID.randomUUID()), 404, "not_found");
            assertError(get(client, "/api/v1/residentes/falha-controlada"), 500, "internal_error");
            HttpResponse<String> response = send(client, HttpRequest.newBuilder(uri("/api/v1/auth/me"))
                    .header("X-Request-Id", "spoofed-personal-information").GET().build());
            assertThat(UUID.fromString(response.headers().firstValue("X-Request-Id").orElseThrow()))
                    .isNotNull();
        }
        account("residente");
        try (HttpClient resident = browser()) {
            login(resident, "residente@example.test", PASSWORD, csrf(resident));
            assertError(get(resident, "/api/v1/residentes"), 403, "forbidden");
        }
    }

    @Test
    void openApiDescribesImplementedEndpointsAndRequiresManagementRole() throws Exception {
        account("supervisor");
        account("residente");
        try (HttpClient client = browser()) {
            assertError(get(client, "/api/v1/openapi"), 401, "unauthorized");
            login(client, "supervisor@example.test", PASSWORD, csrf(client));
            HttpResponse<String> response = get(client, "/api/v1/openapi");
            assertThat(response.statusCode()).isEqualTo(200);
            assertThat(response.headers().firstValue("Cache-Control").orElse("")).contains("no-store");
            JsonNode document = json.readTree(response.body());
            assertThat(document.path("openapi").asText()).startsWith("3.");
            for (String path : new String[] { "/api/v1/auth/me", "/api/v1/auth/login",
                    "/api/v1/auth/logout", "/api/v1/residentes", "/api/v1/supervisores",
                    "/api/v1/alojamentos", "/api/v1/quartos", "/api/v1/responsaveis",
                    "/api/v1/alocacoes", "/api/v1/auditoria", "/api/v1/me/pendencias" }) {
                assertThat(document.path("paths").has(path)).as(path).isTrue();
            }
            assertThat(document.path("components").path("securitySchemes")
                    .path("sessionCookie").path("name").asText()).isEqualTo("SESSION");
            assertThat(response.body()).doesNotContain("passwordHash", "LocalAccountPrincipal",
                    "falha-controlada");
            JsonNode birthDate = document.path("components").path("schemas")
                    .path("ResidentCreateRequest").path("properties").path("birthDate");
            assertThat(birthDate.path("type").asText()).isEqualTo("string");
            assertThat(birthDate.path("format").asText()).isEqualTo("date");
            for (String field : List.of("password", "passwordConfirmation")) {
                JsonNode password = document.path("components").path("schemas")
                        .path("ResidentCreateRequest").path("properties").path(field);
                assertThat(password.path("minLength").asInt()).isEqualTo(8);
                assertThat(password.path("maxLength").asInt()).isEqualTo(72);
            }
            JsonNode schemas = document.path("components").path("schemas");
            assertThat(schemas.path("ResidentUpdateRequest").path("properties").path("extraSemesters").path("maximum").asInt())
                    .isEqualTo(10);
            assertThat(schemas.path("ResidentCreateRequest").path("properties").path("entryYear").path("minimum").asInt())
                    .isEqualTo(1990);
            for (String field : List.of("stage", "expectedExit", "concluded", "minor")) {
                assertThat(schemas.path("Resident").path("properties").path(field).path("readOnly").asBoolean())
                        .as(field).isTrue();
                assertThat(schemas.path("ResidentCreateRequest").path("properties").has(field)).as(field).isFalse();
            }
            for (String request : List.of("ResidentCreateRequest", "ResidentUpdateRequest")) {
                assertThat(schemas.path(request).path("required").toString()).as(request).contains("\"entryYear\"");
                assertThat(schemas.path(request).path("properties").path("entryYear").path("nullable").asBoolean())
                        .as(request).isFalse();
            }
            assertThat(schemas.path("CourseUpdateRequest").path("properties").path("level").path("enum").toString())
                    .contains("MEDIO", "SUPERIOR");
            assertThat(schemas.path("CourseCreateRequest").path("properties").path("durationYears").path("maximum").asInt())
                    .isEqualTo(6);
            assertThat(schemas.path("CourseCreateRequest").path("required").toString()).contains("\"level\"", "\"durationYears\"");
            assertThat(schemas.path("CourseUpdateRequest").path("required").toString()).doesNotContain("level");
            for (String schema : List.of("AccommodationCreateRequest", "AccommodationUpdateRequest", "Accommodation")) {
                assertThat(schemas.path(schema).path("properties").path("ageGroup").path("enum").toString())
                        .as(schema).contains("MENORES", "MAIORES");
                assertThat(schemas.path(schema).path("required").toString()).as(schema).doesNotContain("ageGroup");
            }
            assertThat(schemas.path("AccommodationUnitCreateRequest").path("properties").has("ageGroup")).isFalse();
            JsonNode supervisorCreate = document.path("components").path("schemas").path("SupervisorCreateRequest");
            assertThat(supervisorCreate.path("properties").path("password").path("minLength").asInt()).isEqualTo(8);
            assertThat(supervisorCreate.path("properties").path("passwordConfirmation").path("writeOnly").asBoolean()).isTrue();
            assertThat(supervisorCreate.path("required").toString()).contains("password", "passwordConfirmation");
            assertThat(document.path("components").path("schemas").path("SupervisorUpdateRequest")
                    .path("properties").has("password")).isFalse();
            assertThat(document.path("paths").path("/api/v1/responsaveis").path("post")
                    .path("responses").has("422")).isTrue();
            assertThat(document.path("paths").path("/api/v1/alocacoes").path("post")
                    .path("responses").has("422")).isTrue();
        }
        try (HttpClient resident = browser()) {
            login(resident, "residente@example.test", PASSWORD, csrf(resident));
            assertError(get(resident, "/api/v1/openapi"), 403, "forbidden");
        }
    }

    @Test
    void operationsContractDescribesStrictBodiesAndServerTimeRules() throws Exception {
        account("supervisor");
        try (HttpClient client = browser()) {
            login(client, "supervisor@example.test", PASSWORD, csrf(client));
            HttpResponse<String> response = get(client, "/api/v1/openapi");
            assertThat(response.statusCode()).isEqualTo(200);
            JsonNode document = json.readTree(response.body());
            for (String path : new String[] { "/api/v1/chamadas", "/api/v1/chamadas/contexto",
                    "/api/v1/chamadas/{id}", "/api/v1/chamadas/{id}/registros/{residentId}",
                    "/api/v1/chamadas/{id}/correcoes/{residentId}", "/api/v1/chamadas/{id}/fechamento",
                    "/api/v1/saidas-curtas", "/api/v1/saidas-curtas/elegibilidade",
                    "/api/v1/saidas-curtas/{id}", "/api/v1/saidas-curtas/{id}/decisao",
                    "/api/v1/saidas-curtas/{id}/cancelamento", "/api/v1/saidas-curtas/{id}/partida",
                    "/api/v1/saidas-curtas/{id}/retorno" }) {
                assertThat(document.path("paths").has(path)).as(path).isTrue();
            }
            JsonNode schemas = document.path("components").path("schemas");
            JsonNode plan = schemas.path("ShortExitCreateRequest");
            assertThat(plan.path("properties").has("residentId")).isFalse();
            assertThat(plan.path("additionalProperties").asBoolean()).isFalse();
            // A saída curta é sempre para agora: sem horário enviado e com departureMode opcional.
            assertThat(plan.path("properties").path("departureMode").path("enum").toString())
                    .isEqualTo("[\"NOW\"]");
            assertThat(plan.path("properties").has("requestedDepartureAt")).isFalse();
            assertThat(plan.path("required").toString()).isEqualTo("[\"reason\"]");
            JsonNode edit = schemas.path("ShortExitUpdateRequest");
            assertThat(edit.path("properties").has("requestedDepartureAt")).isFalse();
            assertThat(edit.path("properties").path("departureMode").path("enum").toString())
                    .isEqualTo("[\"NOW\"]");
            List<String> editRequired = new java.util.ArrayList<>();
            edit.path("required").forEach(field -> editRequired.add(field.asText()));
            assertThat(editRequired).containsExactlyInAnyOrder("version", "reason");
            // A decisão da saída curta só rejeita; a liberação é o registro da saída.
            assertThat(schemas.path("ShortExitDecisionRequest").path("properties").path("decision")
                    .path("enum").toString()).isEqualTo("[\"REJECT\"]");
            assertThat(plan.path("properties").path("reason").path("maxLength").asInt()).isEqualTo(2000);
            assertThat(schemas.path("NightCallCorrectionRequest").path("properties")
                    .path("justification").path("minLength").asInt()).isEqualTo(10);
            JsonNode version = schemas.path("ShortExitReturnRequest").path("properties").path("version");
            assertThat(version.path("type").asText()).isEqualTo("integer");
            assertThat(version.path("maximum").asLong()).isEqualTo(Long.MAX_VALUE - 1);
            assertThat(document.path("paths").path("/api/v1/saidas-curtas/{id}/partida").path("post")
                    .path("description").asText()).contains("America/Sao_Paulo", "10 caracteres",
                            "sempre para agora", "/decisao só rejeita", "ATRASADA");
            assertThat(document.path("paths").path("/api/v1/saidas-curtas").path("post").path("description")
                    .asText()).doesNotContain("SCHEDULED");
        }
    }

    @Test
    void openApiIncludesConversationRoutesAndBodies() throws Exception {
        account("supervisor");
        try (HttpClient client = browser()) {
            login(client, "supervisor@example.test", PASSWORD, csrf(client));
            HttpResponse<String> response = get(client, "/api/v1/openapi");
            assertThat(response.statusCode()).isEqualTo(200);
            JsonNode paths = json.readTree(response.body()).path("paths");
            for (String path : List.of("/api/v1/conversas", "/api/v1/conversas/{id}",
                    "/api/v1/conversas/{id}/leitura", "/api/v1/conversas/{id}/mensagens",
                    "/api/v1/conversas/{id}/saidas-abertas", "/api/v1/conversas/mensagens/{id}/midia",
                    "/api/v1/conversas/mensagens/{id}/vinculo", "/api/v1/conversas/sessao",
                    "/api/v1/conversas/sessao/inicio", "/api/v1/conversas/sessao/desconexao",
                    "/api/v1/conversas/sessao/qr")) {
                assertThat(paths.has(path)).as(path).isTrue();
            }
            JsonNode send = paths.path("/api/v1/conversas/{id}/mensagens").path("post");
            assertThat(send.path("requestBody").path("content").has("application/json")).isTrue();
            assertThat(send.path("requestBody").path("content").has("multipart/form-data")).isTrue();
            assertThat(send.path("description").asString()).contains("Idempotency-Key", "supervisor");
            assertThat(paths.path("/api/v1/conversas/mensagens/{id}/midia").path("get").path("responses")
                    .path("200").path("content").has("application/octet-stream")).isTrue();
        }
    }

    @Test
    void openApiIncludesLongExitBodiesAuthorizationRoutesAndGatewayWebhook() throws Exception {
        account("supervisor");
        try (HttpClient client = browser()) {
            login(client, "supervisor@example.test", PASSWORD, csrf(client));
            HttpResponse<String> response = get(client, "/api/v1/openapi");
            assertThat(response.statusCode()).isEqualTo(200);
            JsonNode document = json.readTree(response.body());
            JsonNode paths = document.path("paths");
            for (String path : List.of("/api/v1/saidas-longas", "/api/v1/saidas-longas/elegibilidade",
                    "/api/v1/saidas-longas/{id}", "/api/v1/saidas-longas/{id}/decisao",
                    "/api/v1/saidas-longas/{id}/cancelamento", "/api/v1/saidas-longas/{id}/partida",
                    "/api/v1/saidas-longas/{id}/retorno", "/api/v1/saidas-longas/{id}/reenvio",
                    "/api/v1/saidas-longas/{id}/autorizacao/arquivos",
                    "/api/v1/saidas-longas/{id}/autorizacao/arquivos/{fileId}",
                    "/api/v1/saidas-longas/{id}/autorizacao/arquivos/{fileId}/conferencia",
                    "/api/v1/saidas-longas/{id}/autorizacao/arquivos/{fileId}/recusa",
                    "/api/v1/saidas-longas/{id}/autorizacao/vinculos",
                    "/api/v1/saidas-longas/{id}/autorizacao/nao-vinculados",
                    "/api/v1/integracoes/whatsapp/webhook",
                    "/api/v1/saidas-longas/{id}/documentos/{documentVersionId}/original",
                    "/api/v1/saidas-longas/{id}/documentos/{documentVersionId}/assinado")) {
                assertThat(paths.has(path)).as(path).isTrue();
            }
            JsonNode schemas = document.path("components").path("schemas");
            assertThat(schemas.path("LongExitCreateRequest").path("required").toString()).contains("guardianId");
            assertThat(schemas.path("LongExitCreateRequest").path("additionalProperties").asBoolean(true)).isFalse();
            assertThat(schemas.path("LongExitUpdateRequest").path("properties").path("version")
                    .path("maximum").asLong()).isEqualTo(Long.MAX_VALUE - 1);
            assertThat(paths.path("/api/v1/saidas-longas/{id}/decisao").path("post")
                    .path("requestBody").path("content").path("application/json").path("schema")
                    .path("$ref").asText()).isEqualTo("#/components/schemas/LongExitDecisionRequest");
            assertThat(paths.has("/api/v1/saidas-longas/{id}/reconciliacao")).isFalse();
            assertThat(paths.has("/api/v1/assinaturas/acesso")).isFalse();
            assertThat(paths.has("/api/v1/webhooks/clicksign")).isFalse();
            assertThat(paths.path("/api/v1/saidas-longas/{id}/autorizacao/arquivos/{fileId}/conferencia")
                    .path("post").path("requestBody").path("content").path("application/json").path("schema")
                    .path("$ref").asText()).isEqualTo("#/components/schemas/LongExitAuthorizationConfirmRequest");
            assertThat(paths.path("/api/v1/integracoes/whatsapp/webhook").path("post").path("security")
                    .get(0).has("gatewayHmac")).isTrue();
            assertThat(document.path("components").path("securitySchemes").path("gatewayHmac")
                    .path("name").asText()).isEqualTo("X-Webhook-Hmac");
            assertThat(paths.path("/api/v1/saidas-longas/{id}/autorizacao/arquivos/{fileId}").path("get")
                    .path("responses").path("200").path("content").has("application/octet-stream")).isTrue();
            assertThat(document.toString()).doesNotContainIgnoringCase("clicksign");
        }
    }

    @Test
    void openApiHasNoHealthPathsOrSchemas() throws Exception {
        account("gestor");
        try (HttpClient client = browser()) {
            login(client, "gestor@example.test", PASSWORD, csrf(client));
            HttpResponse<String> response = get(client, "/api/v1/openapi");
            assertThat(response.statusCode()).isEqualTo(200);
            JsonNode document = json.readTree(response.body());
            assertThat(document.path("paths").propertyNames()).isNotEmpty()
                    .noneMatch(path -> path.startsWith("/api/v1/saude") || path.startsWith("/api/v1/minha-saude"));
            assertThat(document.path("components").path("schemas").propertyNames()).isNotEmpty()
                    .noneMatch(name -> name.startsWith("Health"));
        }
    }

    @Test
    void reportingContractHasStrictScoringSnapshotFiltersAndActualDownloadFormats() throws Exception {
        account("supervisor");
        try (HttpClient client = browser()) {
            login(client, "supervisor@example.test", PASSWORD, csrf(client));
            JsonNode document = json.readTree(get(client, "/api/v1/openapi").body());
            JsonNode paths = document.path("paths");
            for (String path : List.of("/limpeza/politica", "/limpeza/avaliacoes", "/limpeza/avaliacoes/{id}/corrigir",
                    "/limpeza/ranking", "/limpeza/indicadores", "/me/limpeza/avaliacoes/{id}",
                    "/relatorios/catalogo", "/relatorios/consultas", "/relatorios/consultas/{id}/linhas",
                    "/relatorios/consultas/{id}/exportacoes", "/relatorios/exportacoes/{id}/arquivo")) {
                assertThat(paths.has("/api/v1" + path)).as(path).isTrue();
            }
            JsonNode schemas = document.path("components").path("schemas");
            JsonNode criteria = schemas.path("CleaningAssessmentCreateRequest").path("properties").path("criteria");
            assertThat(criteria.path("required").size()).isEqualTo(4);
            assertThat(criteria.path("additionalProperties").asBoolean(true)).isFalse();
            assertThat(criteria.path("properties").path("PISO").path("multipleOf").decimalValue()).isEqualByComparingTo("0.1");
            assertThat(schemas.path("CleaningAssessmentCorrectionRequest").path("properties").path("reason").path("minLength").asInt()).isEqualTo(10);
            JsonNode filters = schemas.path("ReportSnapshotCreateRequest").path("properties").path("filters");
            assertThat(filters.path("additionalProperties").asBoolean(true)).isFalse();
            assertThat(filters.path("properties").path("residentId").path("format").asText()).isEqualTo("uuid");
            assertThat(schemas.path("ReportExportRequest").path("properties").path("format").path("enum").toString()).contains("PDF", "XLSX");
            assertThat(paths.path("/api/v1/relatorios/exportacoes/{id}/arquivo").path("get").path("responses").path("200").path("content")
                    .has("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")).isTrue();
            assertThat(paths.path("/api/v1/relatorios/consultas").path("post").path("description").asText()).contains("10.000", "366", "24 horas");
            assertThat(paths.path("/api/v1/relatorios/consultas").path("get").path("description").asText()).contains("sem as linhas", "só a que falhou");
            assertThat(filters.path("properties").path("unitId").path("format").asText()).isEqualTo("uuid");
        }
    }

    @Test
    void communicationsContractDocumentsHumanDecisionsVersionedAcknowledgementAndPrivatePdf() throws Exception {
        account("supervisor");
        try (HttpClient client = browser()) {
            login(client, "supervisor@example.test", PASSWORD, csrf(client));
            JsonNode document = json.readTree(get(client, "/api/v1/openapi").body());
            JsonNode paths = document.path("paths");
            for (String path : List.of("/notificacoes/contexto", "/ocorrencias", "/notificacoes/{id}/converter",
                    "/advertencias", "/residentes/{id}/reincidencias", "/residentes/{id}/termos",
                    "/avisos/{id}/revisar", "/me/comunicacoes/{id}/leitura", "/me/comunicacoes/{id}/ciencia",
                    "/me/termos/{id}/documento")) {
                assertThat(paths.has("/api/v1" + path)).as(path).isTrue();
            }
            JsonNode schemas = document.path("components").path("schemas");
            assertThat(schemas.path("WarningCreateRequest").path("additionalProperties").asBoolean(true)).isFalse();
            assertThat(schemas.path("WarningCreateRequest").path("properties").path("severity").path("enum").size()).isEqualTo(3);
            assertThat(schemas.path("WarningCreateRequest").path("properties").path("justification").path("minLength").asInt()).isEqualTo(10);
            assertThat(schemas.path("TermIssueRequest").path("properties").path("warningIds").path("minItems").asInt()).isEqualTo(2);
            assertThat(schemas.path("TermIssueRequest").path("properties").path("warningIds").path("maxItems").asInt()).isEqualTo(100);
            assertThat(schemas.path("NoticeCreateRequest").path("properties").path("residentIds").path("maxItems").asInt()).isEqualTo(2000);
            JsonNode audience = schemas.path("NoticeCreateRequest").path("properties").path("audience");
            assertThat(audience.path("properties").path("kind").path("enum").size()).isEqualTo(6);
            assertThat(audience.path("additionalProperties").asBoolean(true)).isFalse();
            assertThat(audience.path("properties").has("label")).isFalse();
            assertThat(schemas.path("TermIssueRequest").path("properties").path("confirmed").path("enum").get(0).asBoolean()).isTrue();
            assertThat(schemas.path("CommunicationAcknowledgeRequest").path("properties").path("version").path("type").asText()).isEqualTo("integer");
            assertThat(schemas.path("NoticeRevisionRequest").path("properties").has("residentIds")).isFalse();
            assertThat(paths.path("/api/v1/me/termos/{id}/documento").path("get").path("responses")
                    .path("200").path("content").has("application/pdf")).isTrue();
            assertThat(paths.path("/api/v1/notificacoes/{id}/converter").path("post").path("responses")
                    .path("409").path("content").path("application/json").path("schema").path("$ref").asText())
                    .isEqualTo("#/components/schemas/ApiError");
        }
    }

    @Test
    void operationalHealthAndMetricsAreRestrictedAndHideDetails() throws Exception {
        account("gestor");
        account("residente");
        try (HttpClient client = browser()) {
            assertError(get(client, "/actuator/health"), 401, "unauthorized");
            login(client, "gestor@example.test", PASSWORD, csrf(client));
            HttpResponse<String> health = get(client, "/actuator/health");
            assertThat(health.statusCode()).isEqualTo(200);
            assertThat(json.readTree(health.body()).path("status").asText()).isEqualTo("UP");
            assertThat(health.body()).doesNotContain("components", "jdbc", "password", "database");
            assertThat(get(client, "/actuator/metrics/http.server.requests").statusCode()).isEqualTo(200);
            assertError(get(client, "/actuator/env"), 403, "forbidden");
        }
        try (HttpClient resident = browser()) {
            login(resident, "residente@example.test", PASSWORD, csrf(resident));
            assertError(get(resident, "/actuator/health"), 403, "forbidden");
            assertError(get(resident, "/actuator/metrics"), 403, "forbidden");
        }
    }

    // Conta inexistente e senha errada recebem a mesma mensagem, que vale para qualquer perfil.
    private void assertInvalidCredentials(HttpResponse<String> response) throws Exception {
        assertError(response, 401, "invalid_credentials");
        assertThat(json.readTree(response.body()).path("message").asText()).isEqualTo("Usuário ou senha inválidos.");
    }

    private void assertError(HttpResponse<String> response, int status, String code) throws Exception {
        assertThat(response.statusCode()).isEqualTo(status);
        assertThat(response.headers().firstValue("Content-Type").orElse("")).contains("application/json");
        assertThat(response.headers().firstValue("Cache-Control").orElse("")).contains("no-store");
        JsonNode body = json.readTree(response.body());
        assertThat(body.size()).isEqualTo(3);
        assertThat(body.path("code").asText()).isEqualTo(code);
        assertThat(body.path("message").asText()).isNotBlank();
        UUID requestId = UUID.fromString(body.path("requestId").asText());
        assertThat(response.headers().firstValue("X-Request-Id").orElseThrow())
                .isEqualTo(requestId.toString());
        assertThat(response.body()).doesNotContain("segredo-sintetico", "exception", "trace",
                "password", "spoofed-personal-information");
    }

    private void account(String profile) {
        provisioning.create(br.edu.ifgoiano.sager.TestIdentity.enrollment(profile + "@example.test"), profile + "@example.test", "Pessoa Sintética", profile, PASSWORD.toCharArray());
    }

    private HttpClient browser() {
        return HttpClient.newBuilder().cookieHandler(new CookieManager(null, CookiePolicy.ACCEPT_ALL))
                .followRedirects(HttpClient.Redirect.NEVER).build();
    }

    private URI uri(String path) {
        return URI.create("http://127.0.0.1:" + port + path);
    }

    private HttpResponse<String> get(HttpClient client, String path) throws Exception {
        return send(client, HttpRequest.newBuilder(uri(path)).header("Accept", "application/json")
                .GET().build());
    }

    private String csrf(HttpClient client) throws Exception {
        return json.readTree(get(client, "/api/v1/auth/csrf").body()).path("token").asText();
    }

    private HttpResponse<String> login(HttpClient client, String email, String password, String csrf)
            throws Exception {
        String body = "matricula=" + java.net.URLEncoder.encode(br.edu.ifgoiano.sager.TestIdentity.enrollment(email), java.nio.charset.StandardCharsets.UTF_8)
                + "&password=" + java.net.URLEncoder.encode(password, java.nio.charset.StandardCharsets.UTF_8);
        return send(client, HttpRequest.newBuilder(uri("/api/v1/auth/login"))
                .header("Content-Type", "application/x-www-form-urlencoded").header("X-CSRF-TOKEN", csrf)
                .POST(HttpRequest.BodyPublishers.ofString(body)).build());
    }

    private HttpResponse<String> post(HttpClient client, String path, String body, String csrf)
            throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(uri(path)).header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body));
        if (csrf != null) request.header("X-CSRF-TOKEN", csrf);
        return send(client, request.build());
    }

    private HttpResponse<String> send(HttpClient client, HttpRequest request) throws Exception {
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    @TestConfiguration
    static class FailureConfiguration {
        @Bean
        FailureController failureController() {
            return new FailureController();
        }
    }

    @RestController
    static class FailureController {
        @GetMapping("/api/v1/residentes/falha-controlada")
        Map<String, Object> fail() {
            throw new IllegalStateException("segredo-sintetico");
        }
    }
}
