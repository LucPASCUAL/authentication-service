package com.lpa.authentication_service.model.dto;

/**
  * DTO returned when an entity has been successfully deleted
  *
  * @param message
  * @param id
  */
public record SuccessRemovalDto(
        String message, Long id) {

    public static SuccessRemovalDto of(Long id) {
        return new SuccessRemovalDto("resource has been successfully deleted", id);
    }
}


