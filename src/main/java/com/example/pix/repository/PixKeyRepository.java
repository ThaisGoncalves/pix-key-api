package com.example.pix.repository;

import com.example.pix.entity.PixKey;
import com.example.pix.enums.KeyType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface PixKeyRepository extends JpaRepository<PixKey, UUID> {
    boolean existsByKeyValue(String keyValue);
    long countByAgencyNumberAndAccountNumber(String agency, String conta);
    List<PixKey> findByAgencyNumberAndAccountNumber(String agency, String account);
    List<PixKey> findByKeyType(KeyType keyType);

    List<PixKey> findByClientNameContainingIgnoreCase(String name);

    List<PixKey> findByCreationDateBetween(LocalDateTime start, LocalDateTime end);

    List<PixKey> findByInativationDateBetween(LocalDateTime start, LocalDateTime end);
    List<PixKey> findByClientNameIgnoreCaseAndClientLastNameIgnoreCase(String clientName, String clientLastName);
}
