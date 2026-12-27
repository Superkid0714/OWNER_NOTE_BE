package com.ownernote;

import com.ownernote.estimate.controller.dto.CreateDealRequest;
import com.ownernote.estimate.controller.dto.EstimateParseResult;
import com.ownernote.estimate.controller.dto.SharedDocumentResponse;
import com.ownernote.payment.controller.dto.ChangePaymentDueDateRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;
import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class ApiContractTests {
    private final JsonMapper mapper = JsonMapper.builder().build();

    @Test
    @DisplayName("고객 정보가 없는 견적은 선택 항목을 생략하고 이번 견적의 공급자 정보만 보낸다")
    void omitOptionalEstimateFields() throws IOException {
        JsonNode request = example("/api/v1/deals", "post", "requestBody", "withoutCustomer");
        JsonNode json = serialize(mapper.treeToValue(request, CreateDealRequest.class));

        assertThat(json).isEqualTo(request);
        assertThat(json.has("customer")).isFalse();
        assertThat(json.path("supplier").has("registrationNumber")).isFalse();
    }

    @Test
    @DisplayName("AI 정리 결과에서 확인할 수 없는 값은 null로 유지한다")
    void keepUnknownParseFields() throws IOException {
        JsonNode response = example("/api/v1/estimates/parse", "post", "responses/200", "partialResult");
        JsonNode json = serialize(mapper.treeToValue(response, EstimateParseResult.class));

        assertThat(json).isEqualTo(response);
        assertThat(json.at("/workSchedule/time").isNull()).isTrue();
    }

    @Test
    @DisplayName("입금 예정일을 해제할 때는 날짜 필드를 null로 보낸다")
    void clearPaymentDueDate() {
        JsonNode json = serialize(new ChangePaymentDueDateRequest(null));

        assertThat(json.path("paymentDueDate").isNull()).isTrue();
    }

    @Test
    @DisplayName("공유 청구서는 발송 당시 청구금액과 추가 입금 후 남은 돈을 구분한다")
    void distinguishInvoiceAmountFromRemainingAmount() throws IOException {
        JsonNode response = example("/api/v1/shared/{shareToken}", "get", "responses/200", "partiallyPaid");
        SharedDocumentResponse document = mapper.treeToValue(response, SharedDocumentResponse.class);

        assertThat(document.invoice().invoiceAmount()).isEqualTo(120_000L);
        assertThat(document.invoice().remainingAmount()).isEqualTo(70_000L);
        assertThat(document.invoice().payments()).hasSize(2);
        JsonNode invoice = serialize(document).path("invoice");
        assertThat(invoice.path("payments")).isEqualTo(response.at("/invoice/payments"));
        assertThat(invoice.path("remainingAmount").asLong()).isEqualTo(70_000L);
        assertThat(OffsetDateTime.parse(invoice.path("sendRequestedAt").asString()).toInstant())
                .isEqualTo(OffsetDateTime.parse(response.at("/invoice/sendRequestedAt").asString()).toInstant());
    }

    private JsonNode serialize(Object dto) {
        return mapper.readTree(mapper.writeValueAsBytes(dto));
    }

    private JsonNode example(String path, String method, String body, String name) throws IOException {
        try (InputStream stream = getClass().getResourceAsStream("/static/openapi/ownernote-v1.json")) {
            return mapper.readTree(stream).path("paths").path(path).path(method)
                    .at("/" + body + "/content/application~1json/examples/" + name + "/value");
        }
    }
}
