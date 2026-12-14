package pl.freight.mapper;

import org.springframework.stereotype.Component;
import pl.freight.dto.ClientRequestDTO;
import pl.freight.dto.ClientResponseDTO;
import pl.freight.model.Client;
import pl.freight.dto.*;
import pl.freight.model.*;

@Component
public class ClientMapper {

    public ClientResponseDTO toResponseDTO(Client client) {
        if (client == null) return null;

        ClientResponseDTO dto = new ClientResponseDTO();
        dto.setId(client.getId());
        dto.setCompanyName(client.getCompanyName());
        dto.setNip(client.getNip());
        dto.setEmail(client.getEmail());

        return dto;
    }

    public Client toEntity(ClientRequestDTO dto) {
        if (dto == null) return null;

        Client client = new Client();
        client.setCompanyName(dto.getCompanyName());
        client.setNip(dto.getNip());
        client.setEmail(dto.getEmail());

        return client;
    }
}
