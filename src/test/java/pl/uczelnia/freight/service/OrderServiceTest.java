package pl.uczelnia.freight.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import pl.uczelnia.freight.repository.ClientRepository;
import pl.uczelnia.freight.repository.OrderRepository;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class OrderServiceTest {
    @Mock
    private ClientRepository clientRepository;
    @Mock
    private OrderRepository orderRepository;
    @InjectMocks
    private OrderService orderService;

    @Test
    void createOrder_whenClientDoesNotExist_throwsException() {
        // Arrange
        // Uczymy mocka: "kiedy ktoś zapyta o NIP 123, zwróć null"
        org.mockito.Mockito.when(clientRepository.findByNip("123")).thenReturn(null);

        // Act & Assert
        // Oczekujemy, że kod wewnątrz nawiasów () -> {...} wyrzuci IllegalArgumentException
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            orderService.createOrder("123", 100.0);
        });

        // Sprawdzamy, czy treść rzuconego błędu to dokładnie ta, którą wpisaliśmy w serwisie
        assertEquals("No such client", exception.getMessage());
    }
}
