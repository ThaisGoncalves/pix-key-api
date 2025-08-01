package com.example.pix.entity;

import com.example.pix.enums.KeyType;
import com.example.pix.enums.AccountType;
import com.example.pix.enums.PersonType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;


@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PixKey {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private KeyType keyType;
    @Column(nullable = false, unique = true, length = 77)
    private String keyValue;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private AccountType accountType;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PersonType personType;
    @Column(nullable = false, length = 4)
    private String agencyNumber;
    @Column(nullable = false, length = 8)
    private String accountNumber;
    @Column(nullable = false, length = 30)
    private String clientName;
    @Column(nullable = false, length = 45)
    private String clientLastName;
    @Column(nullable = false)
    private LocalDateTime creationDate;
    @Column
    private LocalDateTime inativationDate;


}