package pl.uczelnia.freight.mapper;

import org.springframework.stereotype.Component;
import pl.uczelnia.freight.dto.*;
import pl.uczelnia.freight.model.*;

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