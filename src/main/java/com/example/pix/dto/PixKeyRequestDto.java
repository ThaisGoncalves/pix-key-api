package com.example.pix.dto;

import com.example.pix.enums.KeyType;
import com.example.pix.enums.AccountType;
import com.example.pix.enums.PersonType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PixKeyRequestDto {
    @NotNull
    private KeyType keyType;
    @NotBlank
    private String keyValue;
    @NotNull
    private AccountType accountType;
    @NotNull
    private PersonType personType;
    @NotBlank
    @Pattern(regexp = "\\d{1,4}")
    private String agencyNumber;
    @NotBlank
    @Pattern(regexp = "\\d{1,8}")
    private String accountNumber;
    @NotBlank
    private String clientName;
    @NotBlank
    private String clientLastName;

}
