package com.example.pix.controller;

import com.example.pix.dto.PixKeyRequestDto;
import com.example.pix.dto.PixKeyResponseDto;
import com.example.pix.entity.PixKey;
import com.example.pix.enums.AccountType;
import com.example.pix.enums.KeyType;
import com.example.pix.enums.PersonType;
import com.example.pix.service.PixKeyService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PixKeyController.class)
class PixKeyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PixKeyService pixService;

    private PixKey pixKey;
    private PixKeyResponseDto responseDto;
    private UUID keyId;

    @BeforeEach
    void setup() {
        keyId = UUID.randomUUID();

        pixKey = new PixKey();
        pixKey.setId(keyId);
        pixKey.setClientName("Maria");
        pixKey.setClientLastName("Souza");
        pixKey.setAgencyNumber("0001");
        pixKey.setAccountNumber("12345678");
        pixKey.setKeyType(KeyType.EMAIL);
        pixKey.setKeyValue("email@teste.com");

        responseDto = PixKeyResponseDto.builder()
                .id(keyId)
                .keyType(KeyType.EMAIL)
                .keyValue("email@teste.com")
                .agencyNumber("0001")
                .accountNumber("12345678")
                .clientName("Maria")
                .clientLastName("Souza")
                .creationDate(LocalDateTime.now())
                .build();
    }

    @Test
    void findById() throws Exception {
        when(pixService.findById(keyId)).thenReturn(pixKey);

        mockMvc.perform(get("/api/pix/" + keyId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clientName").value("Maria"))
                .andExpect(jsonPath("$.keyValue").value("email@teste.com"));
    }

    @Test
    void findByKeyType() throws Exception {
        when(pixService.findByKeyType(KeyType.EMAIL)).thenReturn(List.of(pixKey));

        mockMvc.perform(get("/api/pix/tipo")
                        .param("tipo", "EMAIL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].keyValue").value("email@teste.com"));
    }

    @Test
    void getByNomeSobrenome() throws Exception {
        when(pixService.findByClientNameAndLastName("Maria", "Souza")).thenReturn(List.of(pixKey));

        mockMvc.perform(get("/api/pix/nome-sobrenome")
                        .param("name", "Maria")
                        .param("lastName", "Souza"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].clientName").value("Maria"));
    }

    @Test
    void getByCreationDate() throws Exception {
        LocalDate date = LocalDate.now();
        when(pixService.findByCreationDate(date)).thenReturn(List.of(responseDto));

        mockMvc.perform(get("/api/pix/data-criacao")
                        .param("data", date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].clientName").value("Maria"));
    }

    @Test
    void getByInativationDate() throws Exception {
        LocalDate date = LocalDate.now();
        responseDto.setInativationDate(LocalDateTime.now());

        when(pixService.findByInativationDate(date)).thenReturn(List.of(responseDto));

        mockMvc.perform(get("/api/pix/data-inativacao")
                        .param("data", date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].keyValue").value("email@teste.com"));
    }

    @Test
    void register() throws Exception {
        PixKeyRequestDto dto = buildRequestDto();

        when(pixService.saveKey(any())).thenReturn(keyId);

        mockMvc.perform(post("/api/pix")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Chave registrada com sucesso")));
    }

    @Test
    void updateKey() throws Exception {
        PixKeyRequestDto dto = buildRequestDto();

        when(pixService.updateKey(eq(keyId), any())).thenReturn(responseDto);

        mockMvc.perform(put("/api/pix/" + keyId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.keyValue").value("email@teste.com"));
    }

    @Test
    void inativateKey() throws Exception {
        when(pixService.inativateKey(keyId)).thenReturn(responseDto);

        mockMvc.perform(delete("/api/pix/" + keyId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(keyId.toString()));
    }

    @Test
    void findByAgencyAndAccount() throws Exception {
        when(pixService.findByAgency("0001", "12345678")).thenReturn(List.of(pixKey));

        mockMvc.perform(get("/api/pix/por-agencia-e-conta")
                        .param("agency", "0001")
                        .param("account", "12345678"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].agencyNumber").value("0001"));
    }

    private PixKeyRequestDto buildRequestDto() {
        PixKeyRequestDto dto = new PixKeyRequestDto();
        dto.setKeyType(KeyType.EMAIL);
        dto.setKeyValue("email@teste.com");
        dto.setAccountType(AccountType.CORRENTE);
        dto.setPersonType(PersonType.FISICA);
        dto.setAgencyNumber("0001");
        dto.setAccountNumber("12345678");
        dto.setClientName("Maria");
        dto.setClientLastName("Souza");
        return dto;
    }

}