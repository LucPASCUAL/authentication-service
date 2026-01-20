package com.lpa.authentication_service.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Builder;

/**
  * Credentials DTO used for login and registration<br />
  * Password rules:
  * <ul>
  *     <li>(?=.*[a-z]) = at least one lowercase letter</li>
  *     <li>(?=.*[A-Z]) = at least one uppercase letter</li>
  *     <li>(?=(?:.*\d){2,}) = at least two digits</li>
  *     <li>(?=.*[@$!%*?&]) = at least 1 special character among @$!%*?&</li>
  *     <li>[A-Za-z\d@$!%*?&]+ = allow only letters, numbers, and special characters listed</li>
  * </ul>
  */
@Builder
public record Credentials(
        @NotBlank(message = "username property is mandatory")
        String username,

        @NotBlank(message = "password property is mandatory")
        @Size(min = 8, max = 64, message = "password must be between 8 and 64 characters")
        @Pattern(
                regexp = "(?=.*[a-z])(?=.*[A-Z])(?=(?:.*\\d){2,})(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]+$",
                message = "password must contain at least 1 uppercase, 1 lowercase, 2 digits, and 1 special character authorized (@$!%*?&)"
        )
        String password
) {}
