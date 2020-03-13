package br.com.suxberger.duartecatraca.infrastructure.web.security;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import br.com.suxberger.duartecatraca.domain.usuario.Usuario;
import br.com.suxberger.duartecatraca.util.CollectionUtils;

@SuppressWarnings("serial")
public class LoggedUser implements UserDetails{

	private Usuario usuario;
	private Role role;
	private Collection<? extends GrantedAuthority> roles;
	
	public LoggedUser(Usuario usuario) {
		this.usuario = usuario;
		
		Role role;
		
		if (usuario instanceof Usuario) {
			role = Role.USUARIO;
		} else {
			throw new IllegalStateException("O tipo de usuário não é valido");
		}
		
		this.role = role;
		this.roles = (Collection<? extends GrantedAuthority>) CollectionUtils.listOf(new SimpleGrantedAuthority("ROLE_" + role));
	}
	
	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return roles;
	}

	@Override
	public String getPassword() {
		return usuario.getSenha();
	}

	@Override
	public String getUsername() {
		return usuario.getUsuario();
	}

	@Override
	public boolean isAccountNonExpired() {
		return true;
	}

	@Override
	public boolean isAccountNonLocked() {
		return true;
	}

	@Override
	public boolean isCredentialsNonExpired() {
		return true;
	}

	@Override
	public boolean isEnabled() {
		return true;
	}
	
	public Role getRole() {
		return role;
	}
	
	public Usuario getUsuario() {
		return usuario;
	}

}
