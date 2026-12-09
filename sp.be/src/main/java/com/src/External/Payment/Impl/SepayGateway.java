package com.src.External.Payment.Impl;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.src.Exception.UserFriendlyException;
import com.src.External.Payment.Interface.PaymentGateway;
import com.src.Shared.Config.AppConfig;
import com.src.Shared.HttpRequest.Error.ErrorCodes;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.logging.Logger;

// SePay: QR theo chuẩn VietQR, kiểm tra tiền về bằng API danh sách giao dịch (không cần địa chỉ công khai)
public class SepayGateway implements PaymentGateway {

    private static final Logger LOG = Logger.getLogger(SepayGateway.class.getName());
    private static final String QR_URL = "https://vietqr.app/img";
    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    private final String baseUrl = AppConfig.getOptional("sepay.base-url");
    private final String apiToken = AppConfig.getOptional("sepay.api-token");
    private final String bank = AppConfig.getOptional("sepay.bank");
    private final String accountNumber = AppConfig.getOptional("sepay.account-number");
    // Tài khoản ảo, chỉ ngân hàng bắt buộc VA (BIDV cá nhân) mới cần điền
    private final String vaNumber = AppConfig.getOptional("sepay.va-number");
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(TIMEOUT).build();

    @Override
    public boolean isConfigured() {
        return !baseUrl.isEmpty() && !apiToken.isEmpty() && !bank.isEmpty() && !accountNumber.isEmpty();
    }

    @Override
    public String createQrUrl(String transferCode, BigDecimal amount) {
        return QR_URL + "?acc=" + URLEncoder.encode(vaNumber.isEmpty() ? accountNumber : vaNumber, StandardCharsets.UTF_8)
                + "&bank=" + URLEncoder.encode(bank, StandardCharsets.UTF_8)
                + "&amount=" + amount.toBigInteger()
                + "&des=" + transferCode
                + "&template=compact";
    }

    // GET {baseUrl}/transactions?q=mã&transfer_type=in, cộng các giao dịch đúng tài khoản, đúng nội dung, đúng thời gian
    @Override
    public BigDecimal findReceivedAmount(String transferCode, LocalDateTime from, LocalDateTime to) {
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + "/transactions?transfer_type=in&per_page=100&q=" + transferCode))
                .header("Authorization", "Bearer " + apiToken)
                .header("Accept", "application/json")
                .timeout(TIMEOUT)
                .GET()
                .build();
        try {
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() != 200) {
                LOG.warning("SePay trả về HTTP " + response.statusCode());
                throw new UserFriendlyException(ErrorCodes.PAYMENT_GATEWAY_ERROR);
            }
            // Máy chạy app có thể sai giờ: tính độ lệch với giờ SePay (header Date) rồi dời khung thời gian theo.
            // Máy đúng giờ thì độ lệch gần 0 nên không đổi gì. Không có header thì giữ nguyên khung
            Duration offset = response.headers().firstValue("Date")
                    .map(date -> Duration.between(LocalDateTime.now(),
                            ZonedDateTime.parse(date, DateTimeFormatter.RFC_1123_DATE_TIME)
                                    .withZoneSameInstant(ZoneId.of("Asia/Ho_Chi_Minh"))
                                    .toLocalDateTime()))
                    .orElse(Duration.ZERO);
            LocalDateTime start = from.plus(offset);
            LocalDateTime end = to.plus(offset);
            BigDecimal total = BigDecimal.ZERO;
            for (JsonElement element : JsonParser.parseString(response.body()).getAsJsonObject().getAsJsonArray("data")) {
                JsonObject transaction = element.getAsJsonObject();
                String content = transaction.get("transaction_content").getAsString().toUpperCase();
                // Ngày dạng "2026-12-07 18:30:00" hoặc ISO, chỉ lấy 19 ký tự đầu
                LocalDateTime time = LocalDateTime.parse(transaction.get("transaction_date").getAsString().substring(0, 19).replace(' ', 'T'));
                String account = transaction.get("account_number").getAsString();
                if ((account.equals(accountNumber) || account.equals(vaNumber))
                        && content.contains(transferCode)
                        && !time.isBefore(start) && !time.isAfter(end)) {
                    total = total.add(transaction.get("amount_in").getAsBigDecimal());
                }
            }
            return total;
        } catch (IOException e) {
            LOG.warning("Không gọi được SePay: " + e.getMessage());
            throw new UserFriendlyException(ErrorCodes.PAYMENT_GATEWAY_ERROR);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new UserFriendlyException(ErrorCodes.PAYMENT_GATEWAY_ERROR);
        } catch (IllegalStateException | NullPointerException | DateTimeParseException | IndexOutOfBoundsException
                 | UnsupportedOperationException | NumberFormatException e) {
            LOG.warning("Dữ liệu SePay không đúng định dạng: " + e);
            throw new UserFriendlyException(ErrorCodes.PAYMENT_GATEWAY_ERROR);
        }
    }
}
