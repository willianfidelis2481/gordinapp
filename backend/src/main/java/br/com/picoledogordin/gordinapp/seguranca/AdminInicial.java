package br.com.picoledogordin.gordinapp.seguranca;

import br.com.picoledogordin.gordinapp.seguranca.domain.Perfil;
import br.com.picoledogordin.gordinapp.seguranca.domain.Usuario;
import br.com.picoledogordin.gordinapp.seguranca.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Cria o primeiro administrador quando o banco está vazio.
 * E-mail e senha vêm das variáveis ADMIN_EMAIL e ADMIN_SENHA: nenhuma senha fica no código.
 */
@Component
public class AdminInicial implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInicial.class);
    private static final int TAMANHO_MINIMO_SENHA = 10;

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final String email;
    private final String senha;

    public AdminInicial(UsuarioRepository usuarios, PasswordEncoder encoder,
                        @Value("${app.admin.email:}") String email,
                        @Value("${app.admin.senha:}") String senha) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.email = email;
        this.senha = senha;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (usuarios.count() > 0) {
            return;
        }
        if (email.isBlank() || senha.length() < TAMANHO_MINIMO_SENHA) {
            log.warn("Nenhum usuário cadastrado. Defina ADMIN_EMAIL e ADMIN_SENHA (mínimo {} caracteres) "
                    + "para criar o primeiro administrador.", TAMANHO_MINIMO_SENHA);
            return;
        }
        usuarios.save(new Usuario("Administrador", email.trim(), encoder.encode(senha), Perfil.ADMIN));
        log.info("Administrador inicial criado para {}", email.trim());
    }
}
