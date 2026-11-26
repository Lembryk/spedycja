package pl.uczelnia.spedycja.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import pl.uczelnia.spedycja.repository.KlientRepository;
import pl.uczelnia.spedycja.repository.ZlecenieRepository;

import static org.junit.jupiter.api.Assertions.*;
@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class ZlecenieServiceTest {
    @Mock
   private KlientRepository klientRepository;
    @Mock
    private ZlecenieRepository zlecenieRepository;
    @InjectMocks
    private ZlecenieService zlecenieService;

    @Test
    void utworzZlecenie_GdyKlientNieIstnieje_RzucaWyjatek() {
        // Arrange (Przygotowanie)
        // Uczymy mocka: "kiedy ktoś zapyta o NIP 123, zwróć null"
        org.mockito.Mockito.when(klientRepository.findByNip("123")).thenReturn(null);

        // Act & Assert (Wykonanie i Sprawdzenie)
        // Oczekujemy, że kod wewnątrz nawiasów () -> {...} wyrzuci IllegalArgumentException
        IllegalArgumentException wyjatek = assertThrows(IllegalArgumentException.class, () -> {
            zlecenieService.utworzZlecenie("123", 100.0);
        });

        // Sprawdzamy, czy treść rzuconego błędu to dokładnie ta, którą wpisaliśmy w serwisie
        assertEquals("Nie ma takiego klienta", wyjatek.getMessage());
      }
}