/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.blasdsaidon.fincasdellitoral.proxy;



import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("/georef")
public class GeorefProxyController {

    private static final String GEOREF_BASE = "https://apis.datos.gob.ar/georef/api";
    private final RestTemplate restTemplate;

    public GeorefProxyController(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    // Proxy genérico para /georef/provincias y /georef/localidades
    @GetMapping("/{endpoint}")
    public ResponseEntity<String> proxyGet(
            @PathVariable String endpoint,
            @RequestParam MultiValueMap<String, String> params) {

        String targetUrl = UriComponentsBuilder
                .fromHttpUrl(GEOREF_BASE + "/" + endpoint)
                .queryParams(params)           // reenvía todos los query params tal cual
                .build(true)                   // encode seguro
                .toUriString();

        ResponseEntity<String> upstream = restTemplate.getForEntity(targetUrl, String.class);

        // Devolvemos cuerpo y status del upstream; forzamos JSON en Content-Type
        return ResponseEntity.status(upstream.getStatusCode())
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .body(upstream.getBody());
    }
}

