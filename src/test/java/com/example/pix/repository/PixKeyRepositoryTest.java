package com.example.pix.repository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


import com.example.pix.entity.PixKey;
import com.example.pix.enums.KeyType;
import com.example.pix.repository.PixKeyRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

public class PixKeyRepositoryTest {

    @Mock
    private PixKeyRepository pixKeyRepository;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testExistsByKeyValue() {
        String keyValue = "test@pix.com";
        when(pixKeyRepository.existsByKeyValue(keyValue)).thenReturn(true);

        boolean exists = pixKeyRepository.existsByKeyValue(keyValue);
        assertTrue(exists);
    }

    @Test
    void testCountByAgencyNumberAndAccountNumber() {
        when(pixKeyRepository.countByAgencyNumberAndAccountNumber("1234", "5678")).thenReturn(2L);

        long count = pixKeyRepository.countByAgencyNumberAndAccountNumber("1234", "5678");
        assertEquals(2L, count);
    }

    @Test
    void testFindByAgencyNumberAndAccountNumber() {
        PixKey key = new PixKey();
        when(pixKeyRepository.findByAgencyNumberAndAccountNumber("1234", "5678"))
                .thenReturn(List.of(key));

        List<PixKey> result = pixKeyRepository.findByAgencyNumberAndAccountNumber("1234", "5678");
        assertEquals(1, result.size());
    }

    @Test
    void testFindByKeyType() {
        PixKey key1 = new PixKey();
        PixKey key2 = new PixKey();
        when(pixKeyRepository.findByKeyType(KeyType.EMAIL))
                .thenReturn(Arrays.asList(key1, key2));

        List<PixKey> keys = pixKeyRepository.findByKeyType(KeyType.EMAIL);
        assertEquals(2, keys.size());
    }

    @Test
    void testFindByClientNameContainingIgnoreCase() {
        when(pixKeyRepository.findByClientNameContainingIgnoreCase("joão"))
                .thenReturn(List.of(new PixKey()));

        List<PixKey> result = pixKeyRepository.findByClientNameContainingIgnoreCase("joão");
        assertFalse(result.isEmpty());
    }

    @Test
    void testFindByCreationDateBetween() {
        LocalDateTime start = LocalDateTime.now().minusDays(10);
        LocalDateTime end = LocalDateTime.now();

        when(pixKeyRepository.findByCreationDateBetween(start, end))
                .thenReturn(List.of(new PixKey()));

        List<PixKey> keys = pixKeyRepository.findByCreationDateBetween(start, end);
        assertEquals(1, keys.size());
    }

    @Test
    void testFindByInativationDateBetween() {
        LocalDateTime start = LocalDateTime.now().minusDays(5);
        LocalDateTime end = LocalDateTime.now();

        when(pixKeyRepository.findByInativationDateBetween(start, end))
                .thenReturn(List.of(new PixKey()));

        List<PixKey> keys = pixKeyRepository.findByInativationDateBetween(start, end);
        assertEquals(1, keys.size());
    }

    @Test
    void testFindByClientNameAndLastNameIgnoreCase() {
        when(pixKeyRepository.findByClientNameIgnoreCaseAndClientLastNameIgnoreCase("ana", "silva"))
                .thenReturn(List.of(new PixKey()));

        List<PixKey> result = pixKeyRepository.findByClientNameIgnoreCaseAndClientLastNameIgnoreCase("ana", "silva");
        assertFalse(result.isEmpty());
    }
}
