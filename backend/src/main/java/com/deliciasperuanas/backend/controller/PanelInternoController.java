package com.deliciasperuanas.backend.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

/** Verifica el permiso de acceso al panel interno a través de Spring Security. */
@RestController
@RequestMapping("/api/panel-interno")
public class PanelInternoController {
    @GetMapping("/acceso")
    public Map<String, String> acceso() {
        return Map.of("acceso", "autorizado");
    }
}
