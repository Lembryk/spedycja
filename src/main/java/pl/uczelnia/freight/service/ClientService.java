package pl.uczelnia.freight.service;

import org.springframework.stereotype.Service;
import pl.uczelnia.freight.model.Client;
import pl.uczelnia.freight.repository.ClientRepository;

@Service
public class ClientService {

    private final ClientRepository clientRepository;

    public ClientService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    public Client createClient(Client client) {
        return clientRepository.save(client);
    }

    public Client getClientById(Long id) {
        return clientRepository.findById(id);
    }
    public Client getClientByNip(String nip) {
        return clientRepository.findByNip(nip)
                .orElseThrow(() -> new IllegalArgumentException("Client not found with NIP: " + nip));
    }
    public Client getClientByEmail(String email) {
        return clientRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Client not found with Email: " + email));
    }

}

