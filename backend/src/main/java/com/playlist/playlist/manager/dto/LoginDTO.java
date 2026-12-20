package com.playlist.playlist.manager.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginDTO(
        @NotBlank(message = "O e-mail é obrigatório")
                @Email(message = "Informe um e-mail válido")
                @Size(max = 254, message = "E-mail inválido")
                String email,
        @NotBlank(message = "A senha é obrigatória") @Size(max = 72, message = "Senha inválida")
                String senha) {}
