package SENAI.Ipiranga.com.BlogPessoalss.Service;

import java.nio.charset.Charset;
import java.util.Optional;

import org.apache.commons.codec.binary.Base64;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import SENAI.Ipiranga.com.BlogPessoalss.Model.Usuario;
import SENAI.Ipiranga.com.BlogPessoalss.Model.UsuarioLogin;
import SENAI.Ipiranga.com.BlogPessoalss.Repository.UsuarioRepository;

@Service
public class UsuarioService {

	@Autowired
	private UsuarioRepository repository;
	
	//public Usuario cadastrarUsuario(Usuario usuario) é para cadastramento do Usuario
	//BCrypPasswordEncoder é uma classe e está no springbot (ja existente), encoder é o nome da classe
	//BCrypPasswordEncoder depois do new é um metodo construtor
	//String senhaEncoder = encoder .encode(usuario.getSenha()); - Esta criptogafando a senha do Usuario
	//usuario.setSenha(senhaEncoder); - A senha foi criptografada e a senha será $A?*/ACD@145
	//return repository.save(usuario); - Retornando o Repositorio e salvando os dados do Usuario no banco de dados, além da senha vir criptografada no banco
	public Usuario cadastrarUsuario(Usuario usuario) {
		BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
		String senhaEncoder = encoder .encode(usuario.getSenha());
		usuario.setSenha(senhaEncoder);
		return repository.save(usuario);
		
	}
	
	public Optional<UsuarioLogin> Logar(Optional<UsuarioLogin>user){
		BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
		Optional<Usuario> usuario = repository.findByUsuario(user.get().getUsuario());
	
		if(usuario.isPresent()) {
			if (encoder.matches(user.get().getSenha(), usuario.get().getSenha())) {
				String auth = user.get().getUsuario()+":"+user.get().getSenha();
				byte[] encodedAuth = Base64.encodeBase64(auth.getBytes(Charset.forName("US-ASCII")));
				String authHeader = "Basic " + new String(encodedAuth);
				user.get().setToken(authHeader);
				user.get().setId(usuario.get().getId());
				user.get().setNome(usuario.get().getNome());
				user.get().setFoto(usuario.get().getFoto());
				user.get().setTipo(usuario.get().getTipo());
				return user;
			}
		}
		return null;
	}
}