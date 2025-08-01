package com.example.pix.controller;

import com.example.pix.dto.PixKeyRequestDto;
import com.example.pix.dto.PixKeyResponseDto;
import com.example.pix.entity.PixKey;
import com.example.pix.enums.KeyType;
import com.example.pix.service.PixKeyService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.ValidationException;
import lombok.RequiredArgsConstructor;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;


@RestController
@RequestMapping("/api/pix")
@RequiredArgsConstructor
public class PixKeyController {
    private final PixKeyService pixService;

    @GetMapping("/{id}")
    public ResponseEntity<?> findById(@PathVariable UUID id) {
        try {
            return ResponseEntity.ok(pixService.findById(id));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @GetMapping("/tipo")
    public ResponseEntity<List<PixKey>> findByKeyType(@RequestParam KeyType tipo) {
        return ResponseEntity.ok(pixService.findByKeyType(tipo));
    }

    @GetMapping("/nome-sobrenome")
    public ResponseEntity<List<PixKey>> getByNomeSobrenome(
            @RequestParam String name,
            @RequestParam String lastName) {
        return ResponseEntity.ok(pixService.findByClientNameAndLastName(name, lastName));
    }

    @GetMapping("/data-criacao")
    public ResponseEntity<List<PixKeyResponseDto>> getByCreationDate(
            @RequestParam @DateTimeFormat(pattern = "dd/MM/yyyy") LocalDate data) {
        return ResponseEntity.ok(pixService.findByCreationDate(data));
    }

    @GetMapping("/data-inativacao")
    public ResponseEntity<List<PixKeyResponseDto>> getByInativationDate(
            @RequestParam @DateTimeFormat(pattern = "dd/MM/yyyy") LocalDate data) {
        return ResponseEntity.ok(pixService.findByInativationDate(data));
    }

    @PostMapping
    public ResponseEntity<?> register(@Valid @RequestBody PixKeyRequestDto pixRequestDto) {
        try {
            UUID id = pixService.saveKey(pixRequestDto);
            return ResponseEntity.ok().body("Chave registrada com sucesso. ID: " + id);
        } catch (Exception e) {
            return ResponseEntity.unprocessableEntity().body("Erro: " + e.getMessage());
        }
    }

    @GetMapping("/por-agencia-e-conta")
    public ResponseEntity<List<PixKey>> findByAgencyAndAccount(
            @RequestParam String agency,
            @RequestParam String account) {
        List<PixKey> keys = pixService.findByAgency(agency, account);
        return ResponseEntity.ok(keys);
    }


    @PutMapping("/{id}")
    public ResponseEntity<?> updateKey(@PathVariable UUID id, @RequestBody @Valid PixKeyRequestDto dto) {
        try {
            PixKeyResponseDto response = pixService.updateKey(id, dto);
            return ResponseEntity.ok(response);
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (ValidationException e) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(e.getMessage());
        }
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<?> inativateKey(@PathVariable UUID id) {
        try {
            PixKeyResponseDto response = pixService.inativateKey(id);
            return ResponseEntity.ok(response);
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (ValidationException e) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(e.getMessage()); // HTTP 422
        }
    }


}
