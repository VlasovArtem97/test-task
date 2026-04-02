package test.account.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import test.account.dto.OperationType;
import test.account.dto.WalletRequestDto;
import test.account.exception.GlobalException;
import test.account.service.AccountService;

import java.math.BigDecimal;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class AccountControllerTest {

    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = JsonMapper.builder()
            .addModule(new JavaTimeModule())
            .build();

    @Mock
    private AccountService accountService;

    @InjectMocks
    private AccountController accountController;

    private WalletRequestDto walletRequestDtoOne;

    private final UUID walletId = UUID.randomUUID();

    private static final String PATH_IN_CHANGE_AMOUNT = "/api/v1/wallet";

    private static final String PATH_GET_BALANCE = "/api/v1/wallets/{WALLET_UUID}";

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(accountController)
                .setValidator(new LocalValidatorFactoryBean())
                .setControllerAdvice(new GlobalException())
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .build();

        walletRequestDtoOne = WalletRequestDto.builder()
                .id(walletId)
                .operationType(OperationType.DEPOSIT)
                .amount(BigDecimal.valueOf(1000))
                .build();
    }

    @Test
    void shouldSuccessfullyPerformBalanceChanges() throws Exception {
        mockMvc.perform(post(PATH_IN_CHANGE_AMOUNT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(walletRequestDtoOne)))
                .andExpect(status().isOk());

        verify(accountService, times(1)).createBankingOperation(any());
    }

    @Test
    void shouldReturnBadRequestWhenAmountIsNegative() throws Exception {
        walletRequestDtoOne.setAmount(BigDecimal.valueOf(-1000));

        mockMvc.perform(post(PATH_IN_CHANGE_AMOUNT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(walletRequestDtoOne)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message",
                        containsString("Денежная сумма обязательно должна быть больше нуля")))
                .andExpect(jsonPath("$.message", containsString("-1000")))
                .andExpect(jsonPath("$.reason", is("Некоректный переданный объект")))
                .andExpect(jsonPath("$.status", is("BAD_REQUEST")))
                .andExpect(jsonPath("$.timestamp").exists())
                .andDo(print());

        verify(accountService, never()).createBankingOperation(any());
    }

    @Test
    void shouldReturnBadRequestWhenIdIsNull() throws Exception {
        walletRequestDtoOne.setId(null);

        mockMvc.perform(post(PATH_IN_CHANGE_AMOUNT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(walletRequestDtoOne)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("ID кошелька должен быть обязательно указан")))
                .andExpect(jsonPath("$.message", containsString("null")))
                .andExpect(jsonPath("$.reason", is("Некоректный переданный объект")))
                .andExpect(jsonPath("$.status", is("BAD_REQUEST")))
                .andExpect(jsonPath("$.timestamp").exists())
                .andDo(print());

        verify(accountService, never()).createBankingOperation(any());
    }

    @Test
    void shouldReturnBadRequestWhenOperationTypeIsInvalid() throws Exception {
        String invalidJson = """
                {
                    "id": "00000000-0000-0000-0000-000000000000",
                    "operationType": "dipipi",
                    "amount": 1000
                }
                """;

        mockMvc.perform(post(PATH_IN_CHANGE_AMOUNT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.reason", is("Ошибка десериализации запроса")))
                .andExpect(jsonPath("$.message", containsString("operationType")))
                .andExpect(jsonPath("$.message", containsString("dipipi")))
                .andExpect(jsonPath("$.status", is("BAD_REQUEST")))
                .andExpect(jsonPath("$.timestamp").exists())
                .andDo(print());

        verify(accountService, never()).createBankingOperation(any());
    }

    @Test
    void shouldReturnBalance() throws Exception {
        BigDecimal expectedBalance = new BigDecimal("5000.00");

        when(accountService.findWalletById(walletId))
                .thenReturn(expectedBalance);

        mockMvc.perform(get(PATH_GET_BALANCE, walletId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", is(5000.00)))
                .andDo(print());

        verify(accountService, times(1)).findWalletById(walletId);
    }
}