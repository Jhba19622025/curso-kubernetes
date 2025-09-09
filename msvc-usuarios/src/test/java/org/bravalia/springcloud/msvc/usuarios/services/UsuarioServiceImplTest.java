package org.bravalia.springcloud.msvc.usuarios.services;

import static org.junit.jupiter.api.Assertions.*;


import org.bravalia.springcloud.msvc.usuarios.clients.CursoClienteRest;
import org.bravalia.springcloud.msvc.usuarios.models.entity.Usuario;
import org.bravalia.springcloud.msvc.usuarios.repositories.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceImplTest {

    @Mock
    private UsuarioRepository repository;

    @Mock
    private CursoClienteRest client;

    @InjectMocks
    private UsuarioServiceImpl usuarioService;

    @Test
    void testListar() {
        List<Usuario> usuarios = new ArrayList<>();
        usuarios.add(new Usuario(1L, "John Doe", "john.doe@example.com", "PWD"));

        when(repository.findAll()).thenReturn(usuarios);

        List<Usuario> result = usuarioService.listar();

        assertEquals(1, result.size());
        assertEquals("John Doe", result.get(0).getNombre());
        assertEquals("john.doe@example.com", result.get(0).getEmail());
    }

    @Test
    void testPorId() {
        Usuario usuario = new Usuario(1L, "Jane Smith", "jane.smith@example.com", "pwd");

        when(repository.findById(1L)).thenReturn(Optional.of(usuario));

        Optional<Usuario> result = usuarioService.porId(1L);

        assertTrue(result.isPresent());
        assertEquals("Jane Smith", result.get().getNombre());
        assertEquals("jane.smith@example.com", result.get().getEmail());
    }

    @Test
    void testGuardar() {
        Usuario usuario = new Usuario(1L, "Alice Johnson", "alice.johnson@example.com", "pwd");

        when(repository.save(usuario)).thenReturn(usuario);

        Usuario result = usuarioService.guardar(usuario);

        assertEquals("Alice Johnson", result.getNombre());
        assertEquals("alice.johnson@example.com", result.getEmail());
    }

    @Test
    void testEliminar() {
        usuarioService.eliminar(1L);

        verify(repository, times(1)).deleteById(1L);
        verify(client, times(1)).eliminarCursoUsuarioPorId(1L);
    }

    @Test
    void testListarPorIds() {
        List<Long> ids = List.of(1L, 2L, 3L);
        List<Usuario> usuarios = new ArrayList<>();
        usuarios.add(new Usuario(1L, "Bob Brown", "bob.brown@example.com", "pwd"));
        usuarios.add(new Usuario(2L, "Mary White", "mary.white@example.com", "pwd"));

        when(repository.findAllById(ids)).thenReturn(usuarios);

        List<Usuario> result = usuarioService.listarPorIds(ids);

        assertEquals(2, result.size());
        assertEquals("Bob Brown", result.get(0).getNombre());
        assertEquals("mary.white@example.com", result.get(1).getEmail());
    }

    @Test
    void testPorEmail() {
        Usuario usuario = new Usuario(1L, "Sam Green", "sam.green@example.com", "pwd");

        when(repository.porEmail("sam.green@example.com")).thenReturn(Optional.of(usuario));

        Optional<Usuario> result = usuarioService.porEmail("sam.green@example.com");

        assertTrue(result.isPresent());
        assertEquals("Sam Green", result.get().getNombre());
        assertEquals("sam.green@example.com", result.get().getEmail());
    }

    @Test
    void testExistePorEmail() {
        when(repository.existsByEmail("test@example.com")).thenReturn(true);

        assertTrue(usuarioService.existePorEmail("test@example.com"));
    }
}
