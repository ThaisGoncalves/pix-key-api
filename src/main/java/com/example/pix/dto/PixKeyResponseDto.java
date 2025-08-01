package com.example.pix.dto;

import com.example.pix.enums.KeyType;
import com.example.pix.enums.AccountType;
import com.example.pix.enums.PersonType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PixKeyResponseDto {
    private UUID id;
    private KeyType keyType;
    private String keyValue;
    private AccountType accountType;
    private String agencyNumber;
    private String accountNumber;
    private String clientName;
    private String clientLastName;
    private LocalDateTime creationDate;
    private LocalDateTime inativationDate;
}