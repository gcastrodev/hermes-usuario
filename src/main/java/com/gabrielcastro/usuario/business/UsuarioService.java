package com.gabrielcastro.usuario.business;

import com.gabrielcastro.usuario.business.converter.UsuarioConverter;
import com.gabrielcastro.usuario.business.dto.UsuarioDTO;
import com.gabrielcastro.usuario.infrastructure.entity.Usuario;
import com.gabrielcastro.usuario.infrastructure.exceptions.ConflictException;
import com.gabrielcastro.usuario.infrastructure.exceptions.ResourceNotFoundException;
import com.gabrielcastro.usuario.infrastructure.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UsuarioService {

  private final UsuarioRepository usuarioRepository;
  private final UsuarioConverter usuarioConverter;
  private final PasswordEncoder passwordEncoder;

  public UsuarioDTO salvaUsuario(UsuarioDTO usuarioDTO) {
    emailExistente(usuarioDTO.getEmail());
    usuarioDTO.setSenha(passwordEncoder.encode(usuarioDTO.getSenha()));
    Usuario usuario = usuarioConverter.paraUsuario(usuarioDTO);
    return usuarioConverter.paraUsuarioDTO( usuarioRepository.save(usuario));
  }

  public void emailExistente(String email) {
    try {
      boolean existente =  verificaEmailExistente(email);
      if (existente) {
        throw new ConflictException("Email já cadastrado" + email);
      }
    } catch (ConflictException e) {
      throw new ConflictException("Email já cadastrado" + e.getCause());
    }
  }

  public boolean verificaEmailExistente(String email) {

    return usuarioRepository.existsByEmail(email);
  }

  public Usuario buscaUsuarioPorEmail(String email) {
    return usuarioRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("Email não encontrado " + email));
  }

  public void deletaUsuarioPorEmail(String email) {
    usuarioRepository.deleteByEmail(email);
  }

}
