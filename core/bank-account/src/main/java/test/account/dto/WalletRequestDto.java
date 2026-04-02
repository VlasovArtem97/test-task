package test.account.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WalletRequestDto {

    @NotNull(message = "ID кошелька должен быть обязательно указан")
    private UUID id;

    @NotNull(message = "Тип операции обязательно должен быть указан")
    @JsonFormat(with = JsonFormat.Feature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
    private OperationType operationType;

    @NotNull(message = "Денежная сумма должна быть обязательно указана")
    @Positive(message = "Денежная сумма обязательно должна быть больше нуля")
    private BigDecimal amount;
}
