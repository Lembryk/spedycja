package pl.freight.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pl.freight.integration.AddressSuggestion;
import pl.freight.integration.GeoapifyService;

import java.util.List;

@RestController
@RequestMapping("/addresses")
public class AddressController {
    private final GeoapifyService geoapifyService;

    public AddressController(GeoapifyService geoapifyService) {
        this.geoapifyService = geoapifyService;
    }

    @GetMapping("/suggestions")
    public List<AddressSuggestion> getSuggestions(@RequestParam("text") String text) {
        return geoapifyService.getSuggestions(text);
    }
}
