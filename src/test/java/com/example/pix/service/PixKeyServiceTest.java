package com.example.pix.service;

import com.example.pix.dto.PixKeyRequestDto;
import com.example.pix.dto.PixKeyResponseDto;
import com.example.pix.entity.PixKey;
import com.example.pix.enums.AccountType;
import com.example.pix.enums.KeyType;
import com.example.pix.enums.PersonType;
import com.example.pix.repository.PixKeyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PixKeyServiceTest {

    @InjectMocks
    private PixKeyService service;

    @Mock
    private PixKeyRepository repository;

    private PixKey pixKey;
    private UUID keyId;

    @BeforeEach
    void setup() {
        keyId = UUID.randomUUID();
        pixKey = new PixKey();
        pixKey.setId(keyId);
        pixKey.setKeyType(KeyType.EMAIL);
        pixKey.setKeyValue("email@teste.com");
        pixKey.setAccountType(AccountType.CORRENTE);
        pixKey.setPersonType(PersonType.FISICA);
        pixKey.setAgencyNumber("0001");
        pixKey.setAccountNumber("12345678");
        pixKey.setClientName("Maria");
        pixKey.setClientLastName("Souza");
        pixKey.setCreationDate(LocalDateTime.now());
    }

    @Test
    void saveKey() {
        PixKeyRequestDto dto = buildRequest();
        when(repository.existsByKeyValue(dto.getKeyValue())).thenReturn(false);
        when(repository.countByAgencyNumberAndAccountNumber(dto.getAgencyNumber(), dto.getAccountNumber())).thenReturn(0L);
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        UUID savedId = service.saveKey(dto);
        assertNotNull(savedId);
    }

    @Test
    void listKey() {
        when(repository.findByAgencyNumberAndAccountNumber("0001", "12345678")).thenReturn(List.of(pixKey));
        List<PixKey> result = service.listKey("0001", "12345678");
        assertEquals(1, result.size());
    }

    @Test
    void updateKey() {
        PixKeyRequestDto dto = buildRequest();
        when(repository.findById(keyId)).thenReturn(Optional.of(pixKey));
        when(repository.save(any())).thenReturn(pixKey);

        PixKeyResponseDto updated = service.updateKey(keyId, dto);
        assertEquals("Maria", updated.getClientName());
    }

    @Test
    void findById() {
        when(repository.findById(keyId)).thenReturn(Optional.of(pixKey));
        PixKey result = service.findById(keyId);
        assertEquals(keyId, result.getId());
    }

    @Test
    void findByKeyType() {
        when(repository.findByKeyType(KeyType.EMAIL)).thenReturn(List.of(pixKey));
        List<PixKey> result = service.findByKeyType(KeyType.EMAIL);
        assertEquals(1, result.size());
    }

    @Test
    void findByAgency() {
        when(repository.findByAgencyNumberAndAccountNumber("0001", "12345678")).thenReturn(List.of(pixKey));
        List<PixKey> result = service.findByAgency("0001", "12345678");
        assertEquals(1, result.size());
    }

    @Test
    void findByClientName() {
        when(repository.findByClientNameContainingIgnoreCase("Maria")).thenReturn(List.of(pixKey));
        List<PixKey> result = service.findByClientName("Maria");
        assertEquals(1, result.size());
    }

    @Test
    void findByCreationDate() {
        LocalDate date = pixKey.getCreationDate().toLocalDate();
        when(repository.findByCreationDateBetween(
                date.atStartOfDay(), date.plusDays(1).atStartOfDay()))
                .thenReturn(List.of(pixKey));

        List<PixKeyResponseDto> result = service.findByCreationDate(date);
        assertEquals(1, result.size());
    }

    @Test
    void findByInativationDate() {
        pixKey.setInativationDate(LocalDateTime.now());
        LocalDate date = pixKey.getInativationDate().toLocalDate();

        when(repository.findByInativationDateBetween(
                date.atStartOfDay(), date.plusDays(1).atStartOfDay()))
                .thenReturn(List.of(pixKey));

        List<PixKeyResponseDto> result = service.findByInativationDate(date);
        assertEquals(1, result.size());
    }

    @Test
    void inativateKey() {
        when(repository.findById(keyId)).thenReturn(Optional.of(pixKey));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        PixKeyResponseDto dto = service.inativateKey(keyId);
        assertNotNull(dto.getInativationDate());
    }

    @Test
    void findByClientNameAndLastName() {
        when(repository.findByClientNameIgnoreCaseAndClientLastNameIgnoreCase("Maria", "Souza"))
                .thenReturn(List.of(pixKey));

        List<PixKey> result = service.findByClientNameAndLastName("Maria", "Souza");
        assertEquals(1, result.size());
    }

    private PixKeyRequestDto buildRequest() {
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