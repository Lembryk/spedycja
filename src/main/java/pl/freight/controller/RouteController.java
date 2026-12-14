package pl.freight.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.freight.integration.GeoapifyService;
import pl.freight.integration.RouteEstimate;
import pl.freight.integration.RouteRequest;

@RestController
@RequestMapping("/routes")
public class RouteController {
    private final GeoapifyService geoapifyService;

    public RouteController(GeoapifyService geoapifyService) {
        this.geoapifyService = geoapifyService;
    }

    @PostMapping("/calculate")
    public RouteEstimate calculateRoute(@RequestBody RouteRequest request) {
        return geoapifyService.calculateRoute(request.waypoints());
    }
}
