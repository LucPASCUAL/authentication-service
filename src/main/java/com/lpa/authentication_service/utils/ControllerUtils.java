package com.lpa.authentication_service.utils;

import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

public class ControllerUtils {

    private ControllerUtils() {}

    public static URI getUriForCreatedResource(Long id) {
        return ServletUriComponentsBuilder.fromCurrentRequest() //use to indicate where the new resource is located
                .path("/{id}")
                .buildAndExpand(id)
                .toUri();
    }
}
