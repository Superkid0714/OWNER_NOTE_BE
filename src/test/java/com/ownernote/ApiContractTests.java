package com.ownernote;

import com.ownernote.deal.controller.dto.CompleteWorkRequest;
import com.ownernote.deal.controller.dto.CompleteWorkResponse;
import com.ownernote.deal.controller.dto.DealStage;
import com.ownernote.deal.controller.dto.WorkCompletionInvoiceChoice;
import com.ownernote.estimate.controller.dto.CreateDealRequest;
import com.ownernote.estimate.controller.dto.EstimateParseResult;
import com.ownernote.estimate.controller.dto.SharedDocumentResponse;
import com.ownernote.invoice.controller.dto.InvoiceAction;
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
    private static final String COMPLETE_WORK_PATH = "/api/v1/deals/{dealId}/work/complete";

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

    @Test
    @DisplayName("청구서 없이 넘어가면 한 요청에서 작업 완료와 청구 건너뛰기를 반환한다")
    void completeWorkAndSkipInvoice() throws IOException {
        CompleteWorkResponse response = completeWorkExample("skip", WorkCompletionInvoiceChoice.SKIP_INVOICE);

        assertThat(response.stage()).isEqualTo(DealStage.AWAITING_PAYMENT);
        assertThat(response.invoiceAction()).isEqualTo(InvoiceAction.SKIPPED);
        assertThat(response.remainingAmount()).isPositive();
    }

    @Test
    @DisplayName("청구서 작성을 선택하면 청구 처리 없이 작업 완료 상태를 반환한다")
    void completeWorkBeforeWritingInvoice() throws IOException {
        CompleteWorkResponse response = completeWorkExample("prepare", WorkCompletionInvoiceChoice.PREPARE_INVOICE);

        assertThat(response.stage()).isEqualTo(DealStage.WORK_COMPLETED);
        assertThat(serialize(response).has("invoiceAction")).isFalse();
    }

    @Test
    @DisplayName("전액을 받았다면 작업 완료와 함께 거래를 종료한다")
    void closeAlreadyPaidDeal() throws IOException {
        CompleteWorkResponse response = completeWorkExample("paid", WorkCompletionInvoiceChoice.ALREADY_PAID);

        assertThat(response.stage()).isEqualTo(DealStage.PAID);
        assertThat(response.invoiceAction()).isEqualTo(InvoiceAction.NOT_REQUIRED);
        assertThat(response.remainingAmount()).isZero();
        assertThat(response.fullyPaidAt()).isNotNull();
    }

    private CompleteWorkResponse completeWorkExample(String name, WorkCompletionInvoiceChoice choice) throws IOException {
        JsonNode request = example(COMPLETE_WORK_PATH, "post", "requestBody", name);
        assertThat(serialize(new CompleteWorkRequest(choice))).isEqualTo(request);

        JsonNode json = example(COMPLETE_WORK_PATH, "post", "responses/200", name);
        CompleteWorkResponse response = mapper.treeToValue(json, CompleteWorkResponse.class);
        assertThat(response.workCompletedAt()).isNotNull();
        return response;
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
