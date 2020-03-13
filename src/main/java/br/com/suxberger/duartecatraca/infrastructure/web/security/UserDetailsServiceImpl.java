package br.com.suxberger.duartecatraca.infrastructure.web.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import br.com.suxberger.duartecatraca.domain.usuario.Usuario;
import br.com.suxberger.duartecatraca.domain.usuario.UsuarioRepository;

@Service
public class UserDetailsServiceImpl implements UserDetailsService{

	@Autowired
	private UsuarioRepository repository;
	
	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		
		Usuario usuario = repository.findByUsuario(username);
		
		if (usuario == null) {
			throw new UsernameNotFoundException(username);
		} else {
			return new LoggedUser(usuario);
		}
	}

}
