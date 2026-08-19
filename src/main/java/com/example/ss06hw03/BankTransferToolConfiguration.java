package com.example.ss06hw03;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.function.FunctionToolCallback;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class BankTransferToolConfiguration {

    private static final Logger log = LoggerFactory.getLogger(BankTransferToolConfiguration.class);

    @Bean("bankTransferTool")
    ToolCallback bankTransferTool() {
        return FunctionToolCallback.builder("bank_transfer", this::transfer)
                .description("""
                        Chuyển tiền ngân hàng khi có đủ: sourceAccount, destinationAccount,
                        destinationBank, amount, currency và description.
                        """)
                .inputType(BankTransferRequest.class)
                .build();
    }

    private BankTransferResult transfer(BankTransferRequest request) {
        if (request.amount() == null || request.amount().signum() <= 0) {
            return new BankTransferResult(false, null, "Số tiền chuyển phải lớn hơn 0", Instant.now());
        }

        String transactionId = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        log.info("BANK_TRANSFER_SUCCESS transactionId={} sourceAccount={} destinationAccount={} "
                        + "destinationBank={} amount={} currency={} description={}",
                transactionId,
                request.sourceAccount(),
                request.destinationAccount(),
                request.destinationBank(),
                request.amount(),
                request.currency(),
                request.description());

        return new BankTransferResult(
                true,
                transactionId,
                "Chuyển tiền thành công",
                Instant.now());
    }

    public record BankTransferRequest(
            String sourceAccount,
            String destinationAccount,
            String destinationBank,
            BigDecimal amount,
            String currency,
            String description) {
    }

    public record BankTransferResult(
            boolean success,
            String transactionId,
            String message,
            Instant processedAt) {
    }
}
