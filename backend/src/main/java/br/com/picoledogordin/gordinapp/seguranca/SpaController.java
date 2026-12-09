package br.com.picoledogordin.gordinapp.seguranca;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Quando o front-end é servido pela própria API (implantação no Render), as rotas das telas
 * (ex.: /painel) precisam devolver o index.html; quem decide qual tela mostrar é o React.
 */
@Controller
public class SpaController {

    /** As mesmas rotas declaradas em frontend/src/App.jsx. */
    public static final String[] ROTAS = {
            "/login", "/painel", "/saidas/**", "/acertos/**", "/cadastros", "/cadastros/**"
    };

    @GetMapping({"/login", "/painel", "/saidas/**", "/acertos/**", "/cadastros", "/cadastros/**"})
    public String tela() {
        return "forward:/index.html";
    }
}
