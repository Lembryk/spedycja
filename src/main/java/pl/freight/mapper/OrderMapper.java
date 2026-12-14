package pl.freight.mapper;

import org.springframework.stereotype.Component;
import pl.freight.dto.OrderResponseDTO;
import pl.freight.model.Order;
import pl.freight.dto.*;
import pl.freight.model.*;

@Component
public class OrderMapper {


    private final ClientMapper clientMapper;

    public OrderMapper(ClientMapper clientMapper) {
        this.clientMapper = clientMapper;
    }

    public OrderResponseDTO toResponseDTO(Order order) {
        if (order == null) return null;

        OrderResponseDTO dto = new OrderResponseDTO();
        dto.setId(order.getId());
        dto.setReceiptDate(order.getReceiptDate());
        dto.setPrice(order.getPrice());

        dto.setClient(clientMapper.toResponseDTO(order.getClient()));

        dto.setAcceptanceDate(order.getAcceptanceDate());
        dto.setCompletionDate(order.getCompletionDate());
        dto.setActive(order.isActive());
        dto.setCancelled(order.isCancelled());

        return dto;
    }
}
