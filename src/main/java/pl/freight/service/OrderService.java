package pl.freight.service;

import org.springframework.stereotype.Service;
import pl.freight.model.Client;
import pl.freight.model.Order;
import pl.freight.repository.ClientRepository;
import pl.freight.repository.OrderRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
//todo statusy
@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ClientRepository clientRepository;

    public OrderService(OrderRepository orderRepository, ClientRepository clientRepository) {
        this.orderRepository = orderRepository;
        this.clientRepository = clientRepository;
    }

    public Order createOrder(String nip, BigDecimal price) {
        Client foundClient = clientRepository.findByNip(nip);
        if (foundClient == null) {
            throw new IllegalArgumentException("No such client");
        }
        Order newOrder = new Order();
        newOrder.setPrice(price);
        newOrder.setClient(foundClient);
        newOrder.setReceiptDate(LocalDate.now());
        return orderRepository.save(newOrder);
    }

    public Order cancelOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));
        order.setCancelled(true);
        return orderRepository.save(order);
    }
    public List<Order> getOrdersCustomerId(Long customerId){
        return orderRepository.findByClient_Id(customerId);
    }
    public List<Order> getAll(){
        return orderRepository.findAll();
    }
    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));
    }
}
