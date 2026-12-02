package com.gabrielcastro.usuario.business;

import com.gabrielcastro.usuario.business.converter.UsuarioConverter;
import com.gabrielcastro.usuario.business.dto.EnderecoDTO;
import com.gabrielcastro.usuario.business.dto.TelefoneDTO;
import com.gabrielcastro.usuario.business.dto.UsuarioDTO;
import com.gabrielcastro.usuario.infrastructure.entity.Endereco;
import com.gabrielcastro.usuario.infrastructure.entity.Telefone;
import com.gabrielcastro.usuario.infrastructure.entity.Usuario;
import com.gabrielcastro.usuario.infrastructure.exceptions.ConflictException;
import com.gabrielcastro.usuario.infrastructure.exceptions.ResourceNotFoundException;
import com.gabrielcastro.usuario.infrastructure.repository.EnderecoRepository;
import com.gabrielcastro.usuario.infrastructure.repository.TelefoneRepository;
import com.gabrielcastro.usuario.infrastructure.repository.UsuarioRepository;
import com.gabrielcastro.usuario.infrastructure.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UsuarioService {

  private final UsuarioRepository usuarioRepository;
  private final UsuarioConverter usuarioConverter;
  private final PasswordEncoder passwordEncoder;
  private final JwtUtil jwtUtil;
  private final EnderecoRepository enderecoRepository;
  private final TelefoneRepository telefoneRepository;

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

  public UsuarioDTO buscaUsuarioPorEmail(String email) {
    try {
      return usuarioConverter.paraUsuarioDTO(
          usuarioRepository.findByEmail(email)
              .orElseThrow(
                  () -> new ResourceNotFoundException("Email não encontrado " + email)
              )
      );
    } catch (ResourceNotFoundException e) {
      throw new ResourceNotFoundException("Email não encontrado " + email);
    }
  }


  public void deletaUsuarioPorEmail(String email) {
    usuarioRepository.deleteByEmail(email);
  }

  public UsuarioDTO atualizaDadosUsuario(String token, UsuarioDTO dto) {
    // Aqui busca o email do usuario através do token (retira obrigatoriedade de passar email)
    String email = jwtUtil.extraiEmailPeloToken(token.substring(7));

    // Criptografia de senha
    dto.setSenha(dto.getSenha() != null ? passwordEncoder.encode(dto.getSenha()) : null);

    // Busca os dados do usuario no banco de dados
    Usuario usuarioEntity = usuarioRepository.findByEmail(email).orElseThrow(
        () -> new ResourceNotFoundException("Email não localizado"));

    // Mesclou os dados que recebemos na requisição DTO com os dados do banco de dados
    Usuario usuario = usuarioConverter.atualizaUsuario(dto, usuarioEntity);

    // Salva os dados do usuarios convertido em seguida pega o retorno e converte para UsuarioDTO
    return usuarioConverter.paraUsuarioDTO(usuarioRepository.save(usuario));
  }

  public EnderecoDTO atualizaEndereco(Long idEndereco, EnderecoDTO enderecoDTO) {
    Endereco entity = enderecoRepository.findById(idEndereco).orElseThrow(
        () -> new ResourceNotFoundException("ID não encontrado" + idEndereco));

    Endereco endereco = usuarioConverter.updateEndereco(enderecoDTO, entity);

    return usuarioConverter.paraEnderecoDTO(enderecoRepository.save(endereco));
  }


  public TelefoneDTO atualizaTelefone(Long idTelefone, TelefoneDTO telefoneDTO) {

    Telefone entity = telefoneRepository.findById(idTelefone).orElseThrow(
        () -> new ResourceNotFoundException("Id não encontrado" + idTelefone));

    Telefone telefone = usuarioConverter.updateTelefone(telefoneDTO, entity);

    return usuarioConverter.paraTelefoneDTO(telefoneRepository.save(telefone));
  }

  public EnderecoDTO cadastraEndereco(String token, EnderecoDTO dto) {
    String email = jwtUtil.extraiEmailPeloToken(token.substring(7));
    Usuario usuario = usuarioRepository.findByEmail(email).orElseThrow(
        () -> new ResourceNotFoundException("Email não localizado" + email));

    Endereco endereco = usuarioConverter.paraEnderecoEntity(dto, usuario.getId());
    Endereco enderecoEntity = enderecoRepository.save(endereco);
    return usuarioConverter.paraEnderecoDTO(enderecoEntity);
  }

  public TelefoneDTO cadastraTelefone(String token, TelefoneDTO dto) {
    String email = jwtUtil.extraiEmailPeloToken(token.substring(7));
    Usuario usuario = usuarioRepository.findByEmail(email).orElseThrow(
        () -> new ResourceNotFoundException("Email não localizado" + email));

    Telefone telefone = usuarioConverter.paraTelefoneEntity(dto, usuario.getId());
    Telefone telefoneEntity = telefoneRepository.save(telefone);
    return usuarioConverter.paraTelefoneDTO(telefoneEntity);
  }
}
