        package org.bravalia.springcloud.msvc.usuarios.controllers;

import org.bravalia.springcloud.msvc.usuarios.models.entity.Usuario;
import org.bravalia.springcloud.msvc.usuarios.services.UsuarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;

import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioControllerTest {

    private UsuarioController usuarioController;

    @Mock
    private UsuarioService usuarioService;

    @Mock
    private Environment environment;

    @BeforeEach
    void setUp() {
        usuarioController = new UsuarioController();
        usuarioController.service = usuarioService;
        usuarioController.env = environment;
    }

    @Test
    void listar_DebeRetornarUsuarios() {
        when(usuarioService.listar()).thenReturn(Arrays.asList(new Usuario(1L, "Usuario1", "usuario1@test.com", "password1")));

        ResponseEntity<?> response = usuarioController.listar();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<String, Object> responseBody = (Map<String, Object>) response.getBody();
        List<Usuario> usuarios = (List<Usuario>) responseBody.get("users");
        assertEquals(1, usuarios.size());
        assertEquals("Usuario1", usuarios.get(0).getNombre());
    }

    @Test
    void detalle_ConUsuarioExistente_DebeRetornarUsuario() {
        Usuario usuario = new Usuario(1L, "Usuario1", "usuario1@test.com", "password1");
        when(usuarioService.porId(1L)).thenReturn(Optional.of(usuario));

        ResponseEntity<?> response = usuarioController.detalle(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(usuario, response.getBody());
    }

    @Test
    void detalle_ConUsuarioNoExistente_DebeRetornarNotFound() {
        when(usuarioService.porId(1L)).thenReturn(Optional.empty());

        ResponseEntity<?> response = usuarioController.detalle(1L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    // Se deben agregar pruebas para los métodos crear, editar, eliminar, obtenerAlumnosPorCurso, authorized

    // Pruebas para método validar

    @Test
    void validar_ConErroresEnBindingResult_DebeRetornarBadRequestConErrores() {
        BindingResult bindingResult = Mockito.mock(BindingResult.class);
      //  when(bindingResult.hasErrors()).thenReturn(true);
        when(bindingResult.getFieldErrors()).thenReturn(Arrays.asList(new org.springframework.validation.FieldError("usuario", "nombre", "El nombre es requerido")));

        ResponseEntity<Map<String, String>> response = usuarioController.validar(bindingResult);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("El campo nombre El nombre es requerido", response.getBody().get("nombre"));
    }
}
