package br.com.suxberger.duartecatraca.util;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import br.com.suxberger.duartecatraca.domain.usuario.Usuario;
import br.com.suxberger.duartecatraca.infrastructure.web.security.LoggedUser;

public class SecurityUtils {

	public static LoggedUser loggedUser() {
		Authentication authentication  = SecurityContextHolder.getContext().getAuthentication();
		
		if (authentication instanceof AnonymousAuthenticationToken) {
			return null;
		}
		
		return (LoggedUser) authentication.getPrincipal();
	}
	
	public static Usuario loggedUsusario() {
		LoggedUser loggedUser = loggedUser();
		
		if (loggedUser == null) {
			throw new IllegalStateException("Não existe usuário logado!");
		}
		
		if (!(loggedUser.getUsuario() instanceof Usuario)) {
			throw new IllegalStateException("O usuário não é um USUARIO");
		}
		
		return (Usuario) loggedUser.getUsuario();
	}
}
