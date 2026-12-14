package pl.uczelnia.freight.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.uczelnia.freight.model.Client;
import pl.uczelnia.freight.service.ClientService;
@RestController
@RequestMapping("/clients")
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService){
        this.clientService = clientService;
    }

    @PostMapping
    public ResponseEntity<Client> createClient(@RequestBody Client client) {
        Client created = clientService.createClient(client);
        return ResponseEntity.ok(created);
    }
    @GetMapping("/{id}")
    public ResponseEntity<Client> getClientById(@PathVariable Long id){
        Client client = clientService.getClientById(id);
        return ResponseEntity.ok(client);

    }

    @GetMapping("/nip/{nip}")
    public ResponseEntity<Client> getClientByNip(@PathVariable String nip) {
        Client client = clientService.getClientByNip(nip);
        return ResponseEntity.ok(client);

    }

    @GetMapping("/email/{email}")
        public ResponseEntity<Client> getClientByEmail(@PathVariable String email){
        Client client = clientService.getClientByEmail(email);
        return ResponseEntity.ok(client);
        }
}
