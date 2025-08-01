package com.example.pix.service;

import com.example.pix.dto.PixKeyRequestDto;
import com.example.pix.dto.PixKeyResponseDto;
import com.example.pix.entity.PixKey;
import com.example.pix.enums.KeyType;
import com.example.pix.enums.PersonType;
import com.example.pix.repository.PixKeyRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import jakarta.validation.ValidationException;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@AllArgsConstructor
public class PixKeyService {

    private final PixKeyRepository pixKeyRepository;

    public UUID saveKey(PixKeyRequestDto pixKeyRequestDto) {
        validate(pixKeyRequestDto);

        if (pixKeyRepository.existsByKeyValue(pixKeyRequestDto.getKeyValue())) {
            throw new ValidationException("Chave Pix já cadastrada.");
        }

        long totalKeys = pixKeyRepository.countByAgencyNumberAndAccountNumber(
                pixKeyRequestDto.getAgencyNumber(), pixKeyRequestDto.getAccountNumber());

        int limit = pixKeyRequestDto.getPersonType() == PersonType.FISICA ? 5 : 20;
        if (totalKeys >= limit) {
            throw new ValidationException("Limite de " + limit + " chaves por conta atingido.");
        }

        PixKey key = new PixKey();
        key.setId(UUID.randomUUID());
        key.setKeyType(pixKeyRequestDto.getKeyType());
        key.setKeyValue(pixKeyRequestDto.getKeyValue());
        key.setAccountType(pixKeyRequestDto.getAccountType());
        key.setPersonType(pixKeyRequestDto.getPersonType());
        key.setAgencyNumber(pixKeyRequestDto.getAgencyNumber());
        key.setAccountNumber(pixKeyRequestDto.getAccountNumber());
        key.setClientName(pixKeyRequestDto.getClientName());
        key.setClientLastName(pixKeyRequestDto.getClientLastName());
        key.setCreationDate(LocalDateTime.now());

        pixKeyRepository.save(key);
        return key.getId();
    }

    public List<PixKey> listKey(String agency, String account) {
        return pixKeyRepository.findByAgencyNumberAndAccountNumber(agency, account);
    }
    private int calculateCPF(String value, int initial) {
        int sum = 0;
        for (int i = 0; i < initial - 1; i++) {
            sum += Character.getNumericValue(value.charAt(i)) * (initial - i);
        }
        int rest = sum % 11;
        return (rest < 2) ? 0 : 11 - rest;
    }

    private int calculateCnpj(String valor, int[] pesos) {
        int sum = 0;
        for (int i = 0; i < pesos.length; i++) {
            sum += Character.getNumericValue(valor.charAt(i)) * pesos[i];
        }
        int rest = sum % 11;
        return (rest < 2) ? 0 : 11 - rest;
    }
    private void validate(PixKeyRequestDto pixKeyRequestDto) {
        KeyType keyType = pixKeyRequestDto.getKeyType();
        String valor = pixKeyRequestDto.getKeyValue();

        switch (keyType) {
            case CELULAR:
                if (!valor.matches("^\\+\\d{1,2}\\d{1,3}\\d{9}$")) {
                    throw new ValidationException("Celular inválido.");
                }
                break;
            case EMAIL:
                if (!valor.matches("^.+@.+\\..+$") || valor.length() > 77) {
                    throw new ValidationException("E-mail inválido.");
                }
                break;
            case CPF:
                if (!valor.matches("^\\d{11}$") || !isCpfValid(valor)) {
                    throw new ValidationException("CPF inválido.");
                }
                break;
            case CNPJ:
                if (!valor.matches("^\\d{14}$") || !isCnpjValid(valor)) {
                    throw new ValidationException("CNPJ inválido.");
                }
                break;
            case ALEATORIA:
                if (!valor.matches("^[a-zA-Z0-9]{36}$")) {
                    throw new ValidationException("Chave aleatória inválida.");
                }
                break;
            default:
                throw new ValidationException("Tipo de chave não suportado.");
        }
    }
    private boolean isCpfValid(String cpf) {
        if (cpf.chars().distinct().count() == 1) return false;

        int digito1 = calculateCPF(cpf, 10);
        int digito2 = calculateCPF(cpf, 11);

        return cpf.charAt(9) == Character.forDigit(digito1, 10) &&
                cpf.charAt(10) == Character.forDigit(digito2, 10);
    }
    private boolean isCnpjValid(String cnpj) {
        if (cnpj.chars().distinct().count() == 1) return false;

        int digito1 = calculateCnpj(cnpj, new int[]{5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2});
        int digito2 = calculateCnpj(cnpj, new int[]{6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2});

        return cnpj.charAt(12) == Character.forDigit(digito1, 10) &&
                cnpj.charAt(13) == Character.forDigit(digito2, 10);
    }
    @Transactional
    public PixKeyResponseDto updateKey(UUID id, PixKeyRequestDto dto) {
        PixKey chave = pixKeyRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Chave Pix não encontrada para o ID: " + id));

        if (dto.getKeyType() != null && dto.getKeyType() != chave.getKeyType()) {
            throw new ValidationException("Tipo de chave não pode ser alterado.");
        }

        if (dto.getKeyValue() != null && !dto.getKeyValue().equals(chave.getKeyValue())) {
            throw new ValidationException("Valor da chave não pode ser alterado.");
        }

        if (dto.getAccountType() == null || dto.getAccountType().name().length() > 10) {
            throw new ValidationException("Tipo de conta inválido.");
        }

        if (!dto.getAgencyNumber().matches("\\d{1,4}")) {
            throw new ValidationException("Número da agência deve conter até 4 dígitos numéricos.");
        }

        if (!dto.getAccountNumber().matches("\\d{1,8}")) {
            throw new ValidationException("Número da conta deve conter até 8 dígitos numéricos.");
        }

        if (dto.getClientName() == null || dto.getClientName().length() > 30) {
            throw new ValidationException("Nome do correntista é obrigatório e deve ter até 30 caracteres.");
        }

        if (dto.getClientLastName() != null && dto.getClientLastName().length() > 45) {
            throw new ValidationException("Sobrenome do correntista deve ter até 45 caracteres.");
        }
        if (chave.getInativationDate() != null) {
            throw new ValidationException("Não é permitido alterar chaves inativadas.");
        }
        chave.setAccountType(dto.getAccountType());
        chave.setAgencyNumber(dto.getAgencyNumber());
        chave.setAccountNumber(dto.getAccountNumber());
        chave.setClientName(dto.getClientName());
        chave.setClientLastName(dto.getClientLastName());

        PixKey updatedPixKey = pixKeyRepository.save(chave);

        return PixKeyResponseDto.builder()
                .id(updatedPixKey.getId())
                .keyType(updatedPixKey.getKeyType())
                .keyValue(updatedPixKey.getKeyValue())
                .accountType(updatedPixKey.getAccountType())
                .agencyNumber(updatedPixKey.getAgencyNumber())
                .accountNumber(updatedPixKey.getAccountNumber())
                .clientName(updatedPixKey.getClientName())
                .clientLastName(updatedPixKey.getClientLastName())
                .creationDate(updatedPixKey.getCreationDate())
                .build();
    }
    public PixKey findById(UUID id) {
        return pixKeyRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Chave Pix não encontrada para o ID: " + id));
    }

    public List<PixKey> findByKeyType(KeyType keyType) {
        return pixKeyRepository.findByKeyType(keyType);
    }

    public List<PixKey> findByAgency(String agency, String account) {
        return pixKeyRepository.findByAgencyNumberAndAccountNumber(agency, account);
    }

    public List<PixKey> findByClientName(String nome) {
        return pixKeyRepository.findByClientNameContainingIgnoreCase(nome);
    }

    public List<PixKeyResponseDto> findByCreationDate(LocalDate data) {
        return pixKeyRepository.findByCreationDateBetween(
                        data.atStartOfDay(), data.plusDays(1).atStartOfDay())
                .stream()
                .map(key -> PixKeyResponseDto.builder()
                        .id(key.getId())
                        .keyType(key.getKeyType())
                        .keyValue(key.getKeyValue())
                        .accountType(key.getAccountType())
                        .agencyNumber(key.getAgencyNumber())
                        .accountNumber(key.getAccountNumber())
                        .clientName(key.getClientName())
                        .clientLastName(key.getClientLastName())
                        .creationDate(key.getCreationDate())
                        .inativationDate(key.getInativationDate())
                        .build())
                .toList();
    }

    public List<PixKeyResponseDto> findByInativationDate(LocalDate data) {
        return pixKeyRepository.findByInativationDateBetween(
                        data.atStartOfDay(), data.plusDays(1).atStartOfDay())
                .stream()
                .map(key -> PixKeyResponseDto.builder()
                        .id(key.getId())
                        .keyType(key.getKeyType())
                        .keyValue(key.getKeyValue())
                        .accountType(key.getAccountType())
                        .agencyNumber(key.getAgencyNumber())
                        .accountNumber(key.getAccountNumber())
                        .clientName(key.getClientName())
                        .clientLastName(key.getClientLastName())
                        .creationDate(key.getCreationDate())
                        .inativationDate(key.getInativationDate())
                        .build())
                .toList();
    }

    @Transactional
    public PixKeyResponseDto inativateKey(UUID id) {
        PixKey key = pixKeyRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Chave Pix não encontrada para o ID: " + id));

        if (key.getInativationDate() != null) {
            throw new ValidationException("A chave já foi inativada em: " + key.getInativationDate());
        }

        key.setInativationDate(LocalDateTime.now());
        PixKey inative = pixKeyRepository.save(key);

        return PixKeyResponseDto.builder()
                .id(inative.getId())
                .keyType(inative.getKeyType())
                .keyValue(inative.getKeyValue())
                .accountType(inative.getAccountType())
                .agencyNumber(inative.getAgencyNumber())
                .accountNumber(inative.getAccountNumber())
                .clientName(inative.getClientName())
                .clientLastName(inative.getClientLastName())
                .creationDate(inative.getCreationDate())
                .inativationDate(inative.getInativationDate())
                .build();
    }

    public List<PixKey> findByClientNameAndLastName(String nome, String sobrenome) {
        return pixKeyRepository.findByClientNameIgnoreCaseAndClientLastNameIgnoreCase(nome, sobrenome);
    }
}
