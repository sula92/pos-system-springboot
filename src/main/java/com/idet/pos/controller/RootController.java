package com.idet.pos.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.hateoas.RepresentationModel;
import org.springframework.hateoas.server.core.Relation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
public class RootController {

    @GetMapping("/")
    public Map<String, Object> root() {
        // Minimal root response so GET /pos-system does not fall through to error handling.
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", "POS System API is running");
        response.put("swagger", "/swagger-ui.html");
        response.put("hal", "/api");
        response.put("halExplorer", "/explorer/index.html");
        response.put("customers", "/customer");
        response.put("items", "/item");
        response.put("orders", "/order");
        return response;
    }

    @GetMapping(value = "/api", produces = "application/hal+json")
    public ApiIndexModel apiIndex() {
        // HAL Explorer starts from this document and follows the declared links.
        ApiIndexModel model = new ApiIndexModel();
        model.add(org.springframework.hateoas.Link.of("/api").withSelfRel());
        model.add(org.springframework.hateoas.Link.of("/customer").withRel("customers"));
        model.add(org.springframework.hateoas.Link.of("/item").withRel("items"));
        model.add(org.springframework.hateoas.Link.of("/order").withRel("orders"));
        model.add(org.springframework.hateoas.Link.of("/inventory").withRel("inventory"));
        model.add(org.springframework.hateoas.Link.of("/order-detail/by-order").withRel("order-details"));
        model.add(org.springframework.hateoas.Link.of("/swagger-ui.html").withRel("swagger-ui"));
        model.add(org.springframework.hateoas.Link.of("/explorer").withRel("hal-explorer"));
        return model;
    }

    @GetMapping("/swagger-ui.htm")
    public ResponseEntity<Void> swaggerUiLegacyRedirect() {
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create("/swagger-ui.html"))
                .build();
    }

    @Relation(collectionRelation = "api")
    static class ApiIndexModel extends RepresentationModel<ApiIndexModel> {
    }
}
