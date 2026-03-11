package com.kood.match_me.authentication;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RegisterRequest {
    @NotBlank(message = "First name must not be blank")
    private String firstName;
    @NotNull
    private String lastName;
    @NotBlank(message = "Email must not be blank")
    @Email(message = "Email must be correctly formed")
    private String email;
    @NotBlank(message = "Password must not be blank")
    private String password;
}
