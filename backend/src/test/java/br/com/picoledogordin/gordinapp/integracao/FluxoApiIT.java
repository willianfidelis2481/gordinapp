package br.com.picoledogordin.gordinapp.integracao;

import br.com.picoledogordin.gordinapp.seguranca.domain.Perfil;
import br.com.picoledogordin.gordinapp.seguranca.domain.Usuario;
import br.com.picoledogordin.gordinapp.seguranca.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Sobe a aplicação inteira (API + Flyway + PostgreSQL de teste) e chama os endpoints por HTTP.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("it")
class FluxoApiIT {

    private static final String EMAIL = "admin@teste.com";
    private static final String SENHA = "senha-de-teste-" + System.nanoTime();

    @LocalServerPort int porta;
    @Autowired JdbcTemplate jdbc;
    @Autowired UsuarioRepository usuarios;
    @Autowired PasswordEncoder encoder;

    ApiCliente api;

    @BeforeEach
    void limparBancoEEntrar() {
        jdbc.execute("TRUNCATE acerto, item_saida, saida, manutencao, carrinho, produto, vendedor, usuario "
                + "RESTART IDENTITY CASCADE");
        usuarios.save(new Usuario("Admin", EMAIL, encoder.encode(SENHA), Perfil.ADMIN));
        api = new ApiCliente(porta);
    }

    private void entrar() {
        var r = api.post("/api/auth/login", "{\"email\":\"" + EMAIL + "\",\"senha\":\"" + SENHA + "\"}");
        assertThat(r.status()).isEqualTo(200);
        api.usarToken(r.texto("token"));
    }

    private long criar(String caminho, String json) {
        var r = api.post(caminho, json);
        assertThat(r.status()).as("criar %s: %s", caminho, r.corpo()).isEqualTo(201);
        return r.corpo().path("id").asLong();
    }

    /** Cadastra 2 sabores, 2 vendedores e 2 carrinhos. */
    private void cadastrosBasicos() {
        criar("/api/produtos", "{\"sabor\":\"Coco\",\"preco\":2.50,\"comissaoUnitaria\":0.50}");
        criar("/api/produtos", "{\"sabor\":\"Chocolate\",\"preco\":3.00,\"comissaoUnitaria\":0.50}");
        criar("/api/vendedores", "{\"nome\":\"João\"}");
        criar("/api/vendedores", "{\"nome\":\"Pedro\"}");
        criar("/api/carrinhos", "{\"codigo\":\"C01\"}");
        criar("/api/carrinhos", "{\"codigo\":\"C02\"}");
    }

    private static String saida(long carrinho, long vendedor) {
        return "{\"carrinhoId\":" + carrinho + ",\"vendedorId\":" + vendedor
                + ",\"itens\":[{\"produtoId\":1,\"quantidade\":20},{\"produtoId\":2,\"quantidade\":15}]}";
    }

    @Test
    @DisplayName("CT28 – rotas protegidas sem token respondem 401")
    void semToken() {
        assertThat(api.get("/api/produtos").status()).isEqualTo(401);
        assertThat(api.post("/api/saidas", saida(1, 1)).status()).isEqualTo(401);
    }

    @Test
    @DisplayName("CT29 – token adulterado é rejeitado (401)")
    void tokenAdulterado() {
        entrar();
        var r = api.post("/api/auth/login", "{\"email\":\"" + EMAIL + "\",\"senha\":\"" + SENHA + "\"}");
        String token = r.texto("token");
        String adulterado = token.substring(0, token.length() - 4) + (token.endsWith("AAAA") ? "BBBB" : "AAAA");
        api.usarToken(adulterado);

        assertThat(api.get("/api/produtos").status()).isEqualTo(401);
    }

    @Test
    @DisplayName("CT30 – login: senha errada → 401 genérico; senha certa → 200 com token")
    void login() {
        var errado = api.post("/api/auth/login", "{\"email\":\"" + EMAIL + "\",\"senha\":\"errada-123\"}");
        assertThat(errado.status()).isEqualTo(401);
        assertThat(errado.texto("mensagem")).isEqualTo("E-mail ou senha inválidos.");

        var certo = api.post("/api/auth/login", "{\"email\":\"" + EMAIL + "\",\"senha\":\"" + SENHA + "\"}");
        assertThat(certo.status()).isEqualTo(200);
        assertThat(certo.texto("token")).isNotBlank();
        assertThat(certo.corpo().has("senha")).isFalse();
    }

    @Test
    @DisplayName("CT31 – fluxo completo: saída → devolução → acerto → pagamentos até PAGO")
    void fluxoCompleto() {
        entrar();
        cadastrosBasicos();

        long saidaId = criar("/api/saidas", saida(1, 1));
        var painelAntes = api.get("/api/relatorios/painel");
        assertThat(painelAntes.corpo().path("carrinhosNaRua").asInt()).isEqualTo(1);

        var devolucao = api.post("/api/saidas/" + saidaId + "/devolucao",
                "{\"itens\":[{\"produtoId\":1,\"devolvida\":4,\"avaria\":0},{\"produtoId\":2,\"devolvida\":3,\"avaria\":0}]}");
        assertThat(devolucao.status()).isEqualTo(200);
        assertThat(new BigDecimal(devolucao.texto("valorLiquido"))).isEqualByComparingTo("62.00");
        assertThat(devolucao.texto("status")).isEqualTo("PENDENTE");
        long acertoId = devolucao.corpo().path("id").asLong();

        var parcial = api.post("/api/acertos/" + acertoId + "/pagamentos", "{\"valor\":20.00,\"formaPagamento\":\"PIX\"}");
        assertThat(parcial.texto("status")).isEqualTo("PARCIAL");
        var total = api.post("/api/acertos/" + acertoId + "/pagamentos", "{\"valor\":42.00,\"formaPagamento\":\"DINHEIRO\"}");
        assertThat(total.texto("status")).isEqualTo("PAGO");

        var painel = api.get("/api/relatorios/painel").corpo();
        assertThat(painel.path("carrinhosNaRua").asInt()).isZero();
        assertThat(new BigDecimal(painel.path("vendidoHoje").asString())).isEqualByComparingTo("76.00");
        assertThat(painel.path("acertosPendentes").size()).isZero();
    }

    @Test
    @DisplayName("CT32 – RN01 pela API: segunda saída do mesmo carrinho → 422")
    void rn01() {
        entrar();
        cadastrosBasicos();
        criar("/api/saidas", saida(1, 1));

        var r = api.post("/api/saidas", saida(1, 2));
        assertThat(r.status()).isEqualTo(422);
        assertThat(r.texto("regra")).isEqualTo("RN01");
    }

    @Test
    @DisplayName("CT33 – RN02 pela API: vendedor com carrinho na rua não pega outro → 422")
    void rn02() {
        entrar();
        cadastrosBasicos();
        criar("/api/saidas", saida(1, 1));

        var r = api.post("/api/saidas", saida(2, 1));
        assertThat(r.status()).isEqualTo(422);
        assertThat(r.texto("regra")).isEqualTo("RN02");
    }

    @Test
    @DisplayName("CT34 – dados inválidos → 400 com a lista de campos")
    void validacao() {
        entrar();
        var r = api.post("/api/produtos", "{\"sabor\":\"\",\"preco\":-1,\"comissaoUnitaria\":null}");

        assertThat(r.status()).isEqualTo(400);
        var campos = new ArrayList<String>();
        r.corpo().path("campos").forEach(c -> campos.add(c.path("campo").asString()));
        assertThat(campos).contains("sabor", "preco", "comissaoUnitaria");
    }

    @Test
    @DisplayName("CT35 – duas saídas simultâneas do mesmo carrinho: só uma é gravada")
    void saidasSimultaneas() throws Exception {
        entrar();
        cadastrosBasicos();

        Callable<Integer> pedidoJoao = () -> api.post("/api/saidas", saida(1, 1)).status();
        Callable<Integer> pedidoPedro = () -> api.post("/api/saidas", saida(1, 2)).status();
        List<Integer> status = new ArrayList<>();
        try (var executor = Executors.newFixedThreadPool(2)) {
            for (Future<Integer> f : executor.invokeAll(List.of(pedidoJoao, pedidoPedro))) {
                status.add(f.get());
            }
        }

        assertThat(status).containsOnlyOnce(201);
        assertThat(status).allMatch(s -> s == 201 || s == 409 || s == 422);
        Integer abertas = jdbc.queryForObject("SELECT COUNT(*) FROM saida WHERE status = 'ABERTA'", Integer.class);
        assertThat(abertas).isEqualTo(1);
    }

    @Test
    @DisplayName("CT36 – RN07 pela API: carrinho em manutenção não sai → 422")
    void rn07() {
        entrar();
        cadastrosBasicos();
        assertThat(api.put("/api/carrinhos/2", "{\"codigo\":\"C02\",\"status\":\"MANUTENCAO\"}").status()).isEqualTo(200);

        var r = api.post("/api/saidas", saida(2, 1));
        assertThat(r.status()).isEqualTo(422);
        assertThat(r.texto("regra")).isEqualTo("RN07");
    }

    @Test
    @DisplayName("CT37 – registro inexistente → 404 sem detalhes internos")
    void inexistente() {
        entrar();
        var r = api.get("/api/acertos/999");

        assertThat(r.status()).isEqualTo(404);
        assertThat(r.corpo().toString()).doesNotContain("Exception", "at br.com");
    }

    @Test
    @DisplayName("CT54 – 10 pagamentos simultâneos de R$ 5,00: todos precisam ser somados (R$ 50,00)")
    void pagamentosSimultaneos() throws Exception {
        entrar();
        cadastrosBasicos();
        long saidaId = criar("/api/saidas", saida(1, 1));
        long acertoId = api.post("/api/saidas/" + saidaId + "/devolucao",
                "{\"itens\":[{\"produtoId\":1,\"devolvida\":4,\"avaria\":0},{\"produtoId\":2,\"devolvida\":3,\"avaria\":0}]}")
                .corpo().path("id").asLong(); // líquido R$ 62,00

        Callable<Integer> pagar = () -> api.post("/api/acertos/" + acertoId + "/pagamentos",
                "{\"valor\":5.00,\"formaPagamento\":\"PIX\"}").status();
        try (var executor = Executors.newFixedThreadPool(10)) {
            for (Future<Integer> f : executor.invokeAll(java.util.Collections.nCopies(10, pagar))) {
                assertThat(f.get()).isEqualTo(200);
            }
        }

        BigDecimal pago = jdbc.queryForObject("SELECT valor_pago FROM acerto WHERE id = ?", BigDecimal.class, acertoId);
        assertThat(pago).isEqualByComparingTo("50.00");
    }

    @Test
    @DisplayName("CT58 – S1 pela API: a 6ª senha errada seguida recebe 429 (bloqueio temporário)")
    void limiteDeTentativas() {
        String email = "alvo-" + System.nanoTime() + "@teste.com";
        for (int i = 0; i < 5; i++) {
            assertThat(api.post("/api/auth/login", "{\"email\":\"" + email + "\",\"senha\":\"chute-" + i + "\"}").status())
                    .isEqualTo(401);
        }
        var bloqueado = api.post("/api/auth/login", "{\"email\":\"" + email + "\",\"senha\":\"chute-6\"}");
        assertThat(bloqueado.status()).isEqualTo(429);
        assertThat(bloqueado.texto("mensagem")).contains("Muitas tentativas");
    }

    @Test
    @DisplayName("CT59 – verificação de saúde responde sem login e sem expor dados")
    void saude() {
        var r = api.get("/api/public/saude");
        assertThat(r.status()).isEqualTo(200);
        assertThat(r.texto("status")).isEqualTo("ok");
    }

    @Test
    @DisplayName("CT60 – rotas das telas devolvem a página do front-end; rota desconhecida continua bloqueada")
    void rotasDoFrontEnd() throws Exception {
        var http = java.net.http.HttpClient.newHttpClient();
        for (String rota : List.of("/painel", "/saidas/nova", "/acertos/1", "/cadastros/produtos", "/login")) {
            var resp = http.send(java.net.http.HttpRequest.newBuilder(java.net.URI.create("http://localhost:" + porta + rota)).build(),
                    java.net.http.HttpResponse.BodyHandlers.ofString());
            assertThat(resp.statusCode()).as(rota).isEqualTo(200);
            assertThat(resp.body()).as(rota).contains("<div id=\"root\">");
        }
        var desconhecida = http.send(java.net.http.HttpRequest.newBuilder(java.net.URI.create("http://localhost:" + porta + "/actuator/env")).build(),
                java.net.http.HttpResponse.BodyHandlers.ofString());
        assertThat(desconhecida.statusCode()).isIn(401, 403);
    }

    @Test
    @DisplayName("CT61 – respostas trazem cabeçalhos de segurança (CSP, anti-iframe, nosniff)")
    void cabecalhosDeSeguranca() throws Exception {
        var resp = java.net.http.HttpClient.newHttpClient().send(
                java.net.http.HttpRequest.newBuilder(java.net.URI.create("http://localhost:" + porta + "/painel")).build(),
                java.net.http.HttpResponse.BodyHandlers.ofString());
        assertThat(resp.headers().firstValue("Content-Security-Policy")).get().asString()
                .contains("default-src 'self'", "frame-ancestors 'none'");
        assertThat(resp.headers().firstValue("X-Frame-Options")).contains("DENY");
        assertThat(resp.headers().firstValue("X-Content-Type-Options")).contains("nosniff");
    }
}
