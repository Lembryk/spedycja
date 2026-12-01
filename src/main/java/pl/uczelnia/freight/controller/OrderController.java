package pl.uczelnia.freight.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.uczelnia.freight.Dto.OrderRequestDTO;
import pl.uczelnia.freight.Dto.OrderResponseDTO;
import pl.uczelnia.freight.mapper.OrderMapper;
import pl.uczelnia.freight.model.Order;
import pl.uczelnia.freight.service.OrderService;

import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {
    private final OrderService orderService;
    private final OrderMapper orderMapper;

    public OrderController(OrderService orderService, OrderMapper orderMapper) {
        this.orderService = orderService;
        this.orderMapper = orderMapper;
    }

    @PostMapping
    public ResponseEntity<OrderResponseDTO> createOrder(@RequestBody OrderRequestDTO request) {
        Order created = orderService.createOrder(request.getNip(), request.getPrice());
        return ResponseEntity.ok(orderMapper.toResponseDTO(created));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<OrderResponseDTO> cancelOrder(@PathVariable Long id) {
        return ResponseEntity.ok(orderMapper.toResponseDTO(orderService.cancelOrder(id)));
    }

    @GetMapping
    public ResponseEntity<List<OrderResponseDTO>> getAllOrders() {
        List<OrderResponseDTO> orders = orderService.getAll().stream()
                .map(orderMapper::toResponseDTO)
                .toList();
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponseDTO> getOrderById(@PathVariable Long id) {
        return ResponseEntity.ok(orderMapper.toResponseDTO(orderService.getOrderById(id)));
    }

    @GetMapping("/client/{clientId}")
    public ResponseEntity<List<OrderResponseDTO>> getOrdersByClientId(@PathVariable Long clientId) {
        List<OrderResponseDTO> orders = orderService.getOrdersCustomerId(clientId).stream()
                .map(orderMapper::toResponseDTO)
                .toList();
        return ResponseEntity.ok(orders);
    }
}
