package com.gabrielcastro.usuario.business.converter;

import com.gabrielcastro.usuario.business.dto.EnderecoDTO;
import com.gabrielcastro.usuario.business.dto.TelefoneDTO;
import com.gabrielcastro.usuario.business.dto.UsuarioDTO;
import com.gabrielcastro.usuario.infrastructure.entity.Endereco;
import com.gabrielcastro.usuario.infrastructure.entity.Telefone;
import com.gabrielcastro.usuario.infrastructure.entity.Usuario;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class UsuarioConverter {

  public Usuario paraUsuario(UsuarioDTO usuarioDTO) {
    return Usuario.builder()
        .nome(usuarioDTO.getNome())
        .email(usuarioDTO.getEmail())
        .senha(usuarioDTO.getSenha())
        .enderecos(paraListaEndereco(usuarioDTO.getEnderecos()))
        .telefones(paraListaTelefones(usuarioDTO.getTelefones()))
        .build();
  }

  public List<Endereco> paraListaEndereco(List<EnderecoDTO> enderecoDTO) {
    return enderecoDTO.stream().map(this::paraEndereco).toList();
  }

  public Endereco paraEndereco(EnderecoDTO enderecoDTO) {
    return Endereco.builder()
        .logradouro(enderecoDTO.getLogradouro())
        .numero(enderecoDTO.getNumero())
        .complemento(enderecoDTO.getComplemento())
        .cidade(enderecoDTO.getCidade())
        .estado(enderecoDTO.getEstado())
        .cep(enderecoDTO.getCep())
        .build();
  }

  public List<Telefone>  paraListaTelefones(List<TelefoneDTO> telefoneDTO) {
    return telefoneDTO.stream().map(this::paraTelefone).toList();
  }

  public Telefone paraTelefone(TelefoneDTO telefoneDTO) {
    return Telefone.builder()
        .numero(telefoneDTO.getNumero())
        .ddd(telefoneDTO.getDdd())
        .build();
  }

  public UsuarioDTO paraUsuarioDTO(Usuario usuarioDTO) {
    return UsuarioDTO.builder()
        .nome(usuarioDTO.getNome())
        .email(usuarioDTO.getEmail())
        .senha(usuarioDTO.getSenha())
        .enderecos(paraListaEnderecoDTO(usuarioDTO.getEnderecos()))
        .telefones(paraListaTelefonesDTO(usuarioDTO.getTelefones()))
        .build();
  }

  public List<EnderecoDTO> paraListaEnderecoDTO(List<Endereco> enderecoDTO) {
    return enderecoDTO.stream().map(this::paraEnderecoDTO).toList();
  }

  public EnderecoDTO paraEnderecoDTO(Endereco endereco) {
    return EnderecoDTO.builder()
        .id(endereco.getId())
        .logradouro(endereco.getLogradouro())
        .numero(endereco.getNumero())
        .complemento(endereco.getComplemento())
        .cidade(endereco.getCidade())
        .estado(endereco.getEstado())
        .cep(endereco.getCep())
        .build();
  }

  public List<TelefoneDTO>  paraListaTelefonesDTO(List<Telefone> telefoneDTO) {
    return telefoneDTO.stream().map(this::paraTelefoneDTO).toList();
  }

  public TelefoneDTO paraTelefoneDTO(Telefone telefone) {
    return TelefoneDTO.builder()
        .id(telefone.getId())
        .numero(telefone.getNumero())
        .ddd(telefone.getDdd())
        .build();
  }

  public Usuario atualizaUsuario(UsuarioDTO usuarioDTO, Usuario entity) {
    return Usuario.builder()
        .nome(usuarioDTO.getNome() != null ? usuarioDTO.getNome() : entity.getNome())
        .id(entity.getId())
        .senha(usuarioDTO.getSenha() != null ? usuarioDTO.getSenha() : entity.getSenha())
        .email(usuarioDTO.getEmail() != null ? usuarioDTO.getEmail() : entity.getEmail())
        .enderecos(entity.getEnderecos())
        .telefones(entity.getTelefones())
        .build();
  }

  public Endereco updateEndereco(EnderecoDTO dto, Endereco entity) {
    return Endereco.builder()
        .id(entity.getId())
        .logradouro(dto.getLogradouro() != null ? dto.getLogradouro() : entity.getLogradouro())
        .numero(dto.getNumero() != null ? dto.getNumero() : entity.getNumero())
        .cidade(dto.getCidade() != null ? dto.getCidade() : entity.getCidade())
        .cep(dto.getCep() != null ? dto.getCep() : entity.getCep())
        .complemento(dto.getComplemento()  != null ? dto.getComplemento() : entity.getComplemento())
        .estado(dto.getEstado() != null ? dto.getEstado() : entity.getEstado())
        .build();
  }

  public Telefone updateTelefone(TelefoneDTO dto, Telefone entity) {
    return Telefone.builder()
        .id(entity.getId())
        .ddd(dto.getDdd()  != null ? dto.getDdd() : entity.getDdd())
        .numero(dto.getNumero() != null ? dto.getNumero() : entity.getNumero())
        .build();
  }

  public Endereco paraEnderecoEntity(EnderecoDTO dto, Long idUsuario) {
    return Endereco.builder()
        .logradouro(dto.getLogradouro())
        .cidade(dto.getCidade())
        .cep(dto.getCep())
        .complemento(dto.getComplemento())
        .estado(dto.getEstado())
        .numero(dto.getNumero())
        .usuarioId(idUsuario)
        .build();
  }

  public Telefone paraTelefoneEntity(TelefoneDTO dto, Long idUsuario) {
    return Telefone.builder()
        .ddd(dto.getDdd())
        .numero(dto.getNumero())
        .usuarioId(idUsuario)
        .build();
  }
}
