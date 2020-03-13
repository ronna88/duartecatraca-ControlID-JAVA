package br.com.suxberger.duartecatraca.domain.usuario;

import java.io.Serializable;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

import br.com.suxberger.duartecatraca.util.StringUtils;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
@SuppressWarnings("serial")
public class Usuario implements Serializable {
	
	@EqualsAndHashCode.Include
	@Id
	private Integer id;
	
	@NotBlank(message = "O nome de usuário não pode estar em branco!")
	@Size(max = 10, message = "O nome do usuário não pode conter mais de 10 caracteres")
	private String usuario;
	
	@NotBlank(message = "O nome não pode estar em branco!")
	@Size(max = 50, message = "O nome está muito grande")
	private String nome;
	
	@NotBlank(message = "O email não pode estar em branco!")
	@Email(message = "O email é inválido")
	@Size(max = 50, message = "O email é muito grande")
	private String email;
	
	@NotBlank(message = "A senha não pode estar em branco!")
	@Size(max = 80, message = "A senha é muito grande")
	private String senha;

	
	public void encryptPassword() {
		this.senha = StringUtils.encrypt(this.senha);
	}
}
