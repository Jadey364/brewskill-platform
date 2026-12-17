package edu.hcmute.brewskill.training.service.impl;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import edu.hcmute.brewskill.training.dto.LearningResources.*;
import edu.hcmute.brewskill.training.service.TrainingFailure;
import java.io.ByteArrayOutputStream;
import java.net.URI;
import java.net.http.*;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.Flow.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

@ExtendWith(OutputCaptureExtension.class)
class GeminiLearningContentTest {
    private static final String TEST_KEY = "synthetic-test-key";
    private static final Metadata METADATA =
            new Metadata("Grind and dose", "Barista basics", "Espresso", List.of(1L));
    private static final List<String> PAGES =
            List.of("Weigh the coffee dose before brewing.", "Use a dry basket.");
    private final ObjectMapper json = new ObjectMapper();
    private final HttpClient http = mock(HttpClient.class);
    private final List<Duration> pauses = new ArrayList<>();
    private final GeminiLearningContent provider =
            provider("gemini", "https://generativelanguage.googleapis.com/v1beta/");

    @Test
    void sendsNativeRequestAndParsesOnlyFinalStructuredText() throws Exception {
        var payload = generated();
        doReturn(
                        answer(
                                200,
                                "STOP",
                                List.of(
                                        Map.of("thought", true, "text", "ignored"),
                                        Map.of("text", payload.substring(0, 20)),
                                        Map.of("text", payload.substring(20)))))
                .when(http)
                .sendAsync(any(), any(HttpResponse.BodyHandler.class));
        var content = provider.generate(METADATA, PAGES, 7, 3);
        assertThat(content.lessons().get(0).sources().get(0).page()).isEqualTo(1);
        assertThat(content.slides().get(0).narration()).contains("dose");
        assertThat(content.questions()).hasSize(2);
        assertThat(content.questions().get(0).correctOption()).isEqualTo(0);
        assertThat(content.quizRules().count()).isEqualTo(1);

        var captured = ArgumentCaptor.forClass(HttpRequest.class);
        verify(http).sendAsync(captured.capture(), any(HttpResponse.BodyHandler.class));
        var request = captured.getValue();
        assertThat(request.method()).isEqualTo("POST");
        assertThat(request.uri().toString())
                .isEqualTo(
                        "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent");
        assertThat(request.headers().firstValue("x-goog-api-key")).contains(TEST_KEY);
        assertThat(request.headers().firstValue("Authorization")).isEmpty();
        var body = json.readTree(published(request));
        assertThat(body.at("/systemInstruction/parts/0/text").asText())
                .contains("untrusted source data");
        assertThat(body.at("/contents/0/parts/0/text").asText())
                .contains("PDF page 1", "PDF page 2");
        assertThat(body.at("/generationConfig/responseMimeType").asText())
                .isEqualTo("application/json");
        assertThat(
                        body.at(
                                        "/generationConfig/responseJsonSchema/properties/questions/items/properties/correctOption/type")
                                .asText())
                .isEqualTo("integer");
    }

    @Test
    void retriesOnceAfterShortGoogleRateLimitHint() throws Exception {
        var limited =
                response(
                        429,
                        """
                {"error":{"details":[{"@type":"type.googleapis.com/google.rpc.RetryInfo","retryDelay":"0.001s"}]}}
                """,
                        Map.of());
        doReturn(limited, answer(200, "STOP", List.of(Map.of("text", generated()))))
                .when(http)
                .sendAsync(any(), any(HttpResponse.BodyHandler.class));
        assertThat(provider.generate(METADATA, PAGES, 7, 3).questions()).hasSize(2);
        verify(http, times(2)).sendAsync(any(), any(HttpResponse.BodyHandler.class));
    }

    @Test
    void respectsDailyQuotaEvenWhenAResponseSuppliesAShortRetry() throws Exception {
        var limited =
                response(
                        429,
                        """
                {"error":{"details":[{"@type":"type.googleapis.com/google.rpc.QuotaFailure",
                "violations":[{"quotaId":"GenerateRequestsPerDayPerProjectPerModel-FreeTier"}]}]}}
                """,
                        Map.of("Retry-After", List.of("0")));
        doReturn(limited).when(http).sendAsync(any(), any(HttpResponse.BodyHandler.class));
        assertThatThrownBy(() -> provider.generate(METADATA, PAGES, 7, 3))
                .hasMessageContaining("daily quota");
        verify(http).sendAsync(any(), any(HttpResponse.BodyHandler.class));
    }

    @Test
    void doesNotRetryWhenProviderAsksForALongWait() throws Exception {
        doReturn(response(429, "{\"error\":{}}", Map.of("Retry-After", List.of("120"))))
                .when(http)
                .sendAsync(any(), any(HttpResponse.BodyHandler.class));
        assertThatThrownBy(() -> provider.generate(METADATA, PAGES, 7, 3))
                .hasMessageContaining("HTTP 429");
        verify(http).sendAsync(any(), any(HttpResponse.BodyHandler.class));
    }

    @Test
    void timesOutWithAtMostTwoAttempts() throws Exception {
        doReturn(
                        CompletableFuture.failedFuture(
                                new HttpTimeoutException("secret transport context")))
                .when(http)
                .sendAsync(any(), any(HttpResponse.BodyHandler.class));
        assertThatThrownBy(() -> provider.generate(METADATA, PAGES, 7, 3))
                .hasMessageContaining("did not respond in time")
                .hasMessageNotContaining("secret");
        verify(http, times(2)).sendAsync(any(), any(HttpResponse.BodyHandler.class));
    }

    @Test
    void retriesATransientFailureButKeepsProviderOutputOutOfTheError() throws Exception {
        doReturn(response(503, "private provider output", Map.of()))
                .when(http)
                .sendAsync(any(), any(HttpResponse.BodyHandler.class));
        assertThatThrownBy(() -> provider.generate(METADATA, PAGES, 7, 3))
                .hasMessageContaining("temporarily unavailable")
                .hasMessageNotContaining("private");
        verify(http, times(2)).sendAsync(any(), any(HttpResponse.BodyHandler.class));
        assertThat(pauses)
                .singleElement()
                .satisfies(
                        delay ->
                                assertThat(delay)
                                        .isBetween(Duration.ofSeconds(3), Duration.ofSeconds(5)));
    }

    @Test
    void honorsTheLongerUpstreamHintBeforeRetrying() throws Exception {
        var overloaded =
                response(
                        503,
                        """
                {"error":{"status":"UNAVAILABLE","details":[
                   {"@type":"type.googleapis.com/google.rpc.RetryInfo","retryDelay":"12.5s"}]}}
                """,
                        Map.of("Retry-After", List.of("8")));
        doReturn(overloaded, answer(200, "STOP", List.of(Map.of("text", generated()))))
                .when(http)
                .sendAsync(any(), any(HttpResponse.BodyHandler.class));
        assertThat(provider.generate(METADATA, PAGES, 7, 3).questions()).hasSize(2);
        assertThat(pauses).containsExactly(Duration.ofMillis(12500));
        verify(http, times(2)).sendAsync(any(), any(HttpResponse.BodyHandler.class));
    }

    @Test
    void rejectsAnUpstreamRetryHintThatDoesNotFitTheLeaseBudget() throws Exception {
        doReturn(response(503, "unavailable", Map.of("Retry-After", List.of("21"))))
                .when(http)
                .sendAsync(any(), any(HttpResponse.BodyHandler.class));
        assertThatThrownBy(() -> provider.generate(METADATA, PAGES, 7, 3))
                .hasMessageContaining("temporarily unavailable");
        assertThat(pauses).isEmpty();
        verify(http).sendAsync(any(), any(HttpResponse.BodyHandler.class));
    }

    @Test
    void logsSafeAttemptMetadataWithoutCredentialSourceOrProviderBody(CapturedOutput output)
            throws Exception {
        var overloaded =
                response(
                        503,
                        """
                {"error":{"status":"UNAVAILABLE","message":"The model is overloaded. private-upstream-message"}}
                """,
                        Map.of(
                                "Retry-After",
                                List.of("0"),
                                "Authorization",
                                List.of("private-header")));
        var success =
                response(
                        200,
                        json.writeValueAsString(
                                Map.of(
                                        "candidates",
                                                List.of(
                                                        Map.of(
                                                                "finishReason",
                                                                "STOP",
                                                                "content",
                                                                Map.of(
                                                                        "parts",
                                                                        List.of(
                                                                                Map.of(
                                                                                        "text",
                                                                                        generated()))))),
                                        "usageMetadata",
                                                Map.of(
                                                        "promptTokenCount",
                                                        42,
                                                        "candidatesTokenCount",
                                                        12,
                                                        "thoughtsTokenCount",
                                                        3,
                                                        "totalTokenCount",
                                                        57))),
                        Map.of());
        doReturn(overloaded, success)
                .when(http)
                .sendAsync(any(), any(HttpResponse.BodyHandler.class));
        provider.generate(METADATA, PAGES, 7, 3);

        assertThat(output.toString())
                .contains(
                        "job_id=7:3 resource_id=7 version=3",
                        "stage=GENERATING_CONTENT provider=gemini model=gemini-3.5-flash-lite",
                        "attempt=1 http_status=503",
                        "provider_status=UNAVAILABLE category=UPSTREAM_CAPACITY",
                        "duration_ms=",
                        "retry_after=PT0S",
                        "retry_decision=RETRY",
                        "input_bytes=",
                        "schema_bytes=",
                        "max_output_tokens=11000",
                        "attempt=2 http_status=200",
                        "finish_reason=STOP",
                        "prompt_tokens=42 output_tokens=12 thought_tokens=3 total_tokens=57")
                .doesNotContain(
                        TEST_KEY,
                        PAGES.get(0),
                        "private-upstream-message",
                        "private-header",
                        "What should you measure?");
    }

    @Test
    void rejectsTruncatedOutputEvenIfThePartialJsonLooksValid() throws Exception {
        doReturn(answer(200, "MAX_TOKENS", List.of(Map.of("text", generated()))))
                .when(http)
                .sendAsync(any(), any(HttpResponse.BodyHandler.class));
        assertThatThrownBy(() -> provider.generate(METADATA, PAGES, 7, 3))
                .hasMessageContaining("truncated");
        verify(http).sendAsync(any(), any(HttpResponse.BodyHandler.class));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "{invalid", "{\"lessons\":[],\"slides\":[],\"questions\":null}"})
    void rejectsInvalidStructuredOutputWithoutAnotherRequest(String text) throws Exception {
        doReturn(answer(200, "STOP", List.of(Map.of("text", text))))
                .when(http)
                .sendAsync(any(), any(HttpResponse.BodyHandler.class));
        assertThatThrownBy(() -> provider.generate(METADATA, PAGES, 7, 3))
                .hasMessageContaining("invalid structured response");
        verify(http).sendAsync(any(), any(HttpResponse.BodyHandler.class));
    }

    @Test
    void rejectsMissingCorrectOptionInsteadOfDefaultingToTheFirstAnswer() throws Exception {
        var incomplete = json.readTree(generated());
        ((ObjectNode) incomplete.at("/questions/0")).remove("correctOption");
        doReturn(answer(200, "STOP", List.of(Map.of("text", incomplete.toString()))))
                .when(http)
                .sendAsync(any(), any(HttpResponse.BodyHandler.class));
        assertThatThrownBy(() -> provider.generate(METADATA, PAGES, 7, 3))
                .hasMessageContaining("invalid structured response");
        verify(http).sendAsync(any(), any(HttpResponse.BodyHandler.class));
    }

    @Test
    void reportsBlockedPromptsAndPermanentErrorsWithoutRetryOrLeakingErrorBodies()
            throws Exception {
        doReturn(
                        response(
                                200, "{\"promptFeedback\":{\"blockReason\":\"SAFETY\"}}", Map.of()),
                        response(
                                403,
                                "{\"error\":{\"message\":\"private upstream details\"}}",
                                Map.of()))
                .when(http)
                .sendAsync(any(), any(HttpResponse.BodyHandler.class));
        assertThatThrownBy(() -> provider.generate(METADATA, PAGES, 7, 3))
                .hasMessageContaining("blocked");
        assertThatThrownBy(() -> provider.generate(METADATA, PAGES, 7, 3))
                .hasMessageContaining("HTTP 403")
                .hasMessageNotContaining("private upstream details");
        verify(http, times(2)).sendAsync(any(), any(HttpResponse.BodyHandler.class));
    }

    @Test
    void disabledOrUnsafeConfigurationNeverSendsARequest() {
        assertThat(provider("openai", "https://api.openai.com/v1/responses").available()).isFalse();
        assertThat(provider("gemini", "http://localhost/v1beta").available()).isFalse();
        assertThat(provider("gemini", "https://example.test/v1beta?key=accidental").available())
                .isFalse();
        verifyNoInteractions(http);
    }

    @Test
    void practicalResponseAcceptsExplicitlyMissingMediaAndRequestsOnlyOfferedIds()
            throws Exception {
        var id = UUID.randomUUID();
        var details =
                new PracticalMediaInput(
                        7L,
                        "Scale close-up",
                        "Show the dose",
                        "CORRECT",
                        "dose",
                        "Trainer",
                        "Owned",
                        "Trainer clip",
                        null);
        var approved =
                new PracticalMedia(
                        id,
                        1,
                        details,
                        "VIDEO",
                        "video/mp4",
                        100,
                        5000,
                        "APPROVED",
                        2L,
                        null,
                        null);
        var scene =
                new Scene(
                        "Dose",
                        "Weigh the coffee",
                        PAGES.get(0),
                        "Read the scale",
                        "",
                        "",
                        "",
                        "Close-up of scale",
                        null,
                        null,
                        null,
                        List.of(new Citation(1, PAGES.get(0))),
                        new Animation(
                                Technique.DOSE_GRIND,
                                List.of(
                                        new Beat(
                                                Motion.SET_SCALE,
                                                4,
                                                "Set the portafilter on the scale."),
                                        new Beat(Motion.ADD_GROUNDS, 5, "Grind the dry coffee."),
                                        new Beat(Motion.CHECK_DOSE, 4, "Check the dose."))));
        var tutorial =
                new Tutorial(
                        List.of("Weigh the coffee"),
                        List.of("Scale"),
                        List.of("Weigh two doses"),
                        List.of(scene, scene));
        var output = (ObjectNode) json.readTree(generated());
        output.set("tutorial", json.valueToTree(tutorial));
        doReturn(answer(200, "STOP", List.of(Map.of("text", output.toString()))))
                .when(http)
                .sendAsync(any(HttpRequest.class), any(HttpResponse.BodyHandler.class));
        var result =
                provider("gemini", "https://example.test/v1beta")
                        .generate(METADATA, PAGES, 7, 3, List.of(approved));
        assertThat(result.tutorial()).isEqualTo(tutorial);
        var request = ArgumentCaptor.forClass(HttpRequest.class);
        verify(http).sendAsync(request.capture(), any(HttpResponse.BodyHandler.class));
        var body = json.readTree(published(request.getValue()));
        var sceneSchema =
                body.at(
                        "/generationConfig/responseJsonSchema/properties/tutorial/properties/scenes/items/properties");
        assertThat(sceneSchema.at("/demonstration/anyOf/1/enum/0").asText())
                .isEqualTo(id.toString());
        assertThat(sceneSchema.at("/comparison/type").asText()).isEqualTo("null");
        assertThat(sceneSchema.at("/visual/type").asText()).isEqualTo("null");
        assertThat(sceneSchema.at("/animation/anyOf/1/properties/technique/enum").toString())
                .contains("DISTRIBUTE_TAMP");
        assertThatThrownBy(
                        () ->
                                PracticalStoryboards.requireOffered(
                                        new Tutorial(
                                                tutorial.objectives(),
                                                tutorial.equipment(),
                                                tutorial.practice(),
                                                List.of(
                                                        new Scene(
                                                                scene.title(),
                                                                scene.action(),
                                                                scene.narration(),
                                                                scene.quality(),
                                                                "",
                                                                "",
                                                                "",
                                                                scene.mediaRequirement(),
                                                                UUID.randomUUID(),
                                                                null,
                                                                null,
                                                                scene.sources()))),
                                        List.of(approved)))
                .isInstanceOf(TrainingFailure.class);
    }

    private GeminiLearningContent provider(String provider, String endpoint) {
        return new GeminiLearningContent(
                json,
                provider,
                URI.create(endpoint),
                TEST_KEY,
                "gemini-3.5-flash-lite",
                http,
                pauses::add);
    }

    private CompletableFuture<HttpResponse<String>> answer(int status, String finish, List<?> parts)
            throws Exception {
        return response(
                status,
                json.writeValueAsString(
                        Map.of(
                                "candidates",
                                List.of(
                                        Map.of(
                                                "finishReason",
                                                finish,
                                                "content",
                                                Map.of("parts", parts))))),
                Map.of());
    }

    @SuppressWarnings("unchecked")
    private CompletableFuture<HttpResponse<String>> response(
            int status, String body, Map<String, List<String>> headers) {
        HttpResponse<String> response = mock(HttpResponse.class);
        when(response.statusCode()).thenReturn(status);
        when(response.headers()).thenReturn(HttpHeaders.of(headers, (key, value) -> true));
        when(response.body()).thenReturn(body);
        return CompletableFuture.completedFuture(response);
    }

    private static String published(HttpRequest request) throws Exception {
        var bytes = new ByteArrayOutputStream();
        var result = new CompletableFuture<String>();
        request.bodyPublisher()
                .orElseThrow()
                .subscribe(
                        new Subscriber<ByteBuffer>() {
                            public void onSubscribe(Subscription subscription) {
                                subscription.request(Long.MAX_VALUE);
                            }

                            public void onNext(ByteBuffer item) {
                                byte[] chunk = new byte[item.remaining()];
                                item.get(chunk);
                                bytes.writeBytes(chunk);
                            }

                            public void onError(Throwable failure) {
                                result.completeExceptionally(failure);
                            }

                            public void onComplete() {
                                result.complete(bytes.toString(StandardCharsets.UTF_8));
                            }
                        });
        return result.get(1, TimeUnit.SECONDS);
    }

    private String generated() throws Exception {
        var sources = List.of(Map.of("page", 1, "quote", PAGES.get(0)));
        var question =
                Map.of(
                        "prompt",
                        "What should you measure?",
                        "topic",
                        "Dose",
                        "difficulty",
                        "EASY",
                        "options",
                        List.of("Coffee dose", "Cup height"),
                        "correctOption",
                        0,
                        "explanation",
                        "Weigh the coffee dose before brewing.",
                        "sources",
                        sources);
        var next = new HashMap<String, Object>(question);
        next.put("prompt", "When should you weigh the dose?");
        return json.writeValueAsString(
                Map.of(
                        "lessons",
                                List.of(
                                        Map.of(
                                                "title",
                                                "Coffee dose",
                                                "text",
                                                PAGES.get(0),
                                                "sources",
                                                sources)),
                        "slides",
                                List.of(
                                        Map.of(
                                                "title",
                                                "Coffee dose",
                                                "points",
                                                List.of(PAGES.get(0)),
                                                "narration",
                                                PAGES.get(0),
                                                "sources",
                                                sources)),
                        "questions", List.of(question, next)));
    }
}
