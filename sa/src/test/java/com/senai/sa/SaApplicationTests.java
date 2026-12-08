package com.senai.sa;

import com.senai.sa.dtos.RecursoDto;
import com.senai.sa.dtos.ReservaDto;
import com.senai.sa.dtos.UsuarioDto;
import com.senai.sa.entities.ReservaEntity;
import com.senai.sa.enums.TipoRecurso;
import com.senai.sa.repositories.RecursoRepository;
import com.senai.sa.repositories.ReservaRepository;
import com.senai.sa.repositories.UsuarioRepository;
import com.senai.sa.services.RecursoService;
import com.senai.sa.services.ReservaService;
import com.senai.sa.services.UsuarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.*;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:reservas_testes;MODE=MariaDB;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "reservas.inicial.email=teste@reservas.local",
        "reservas.inicial.senha=SenhaInicial123"
})
@AutoConfigureMockMvc
class SaApplicationTests {
    @Autowired private MockMvc mvc;
    @Autowired private UsuarioService usuarios;
    @Autowired private RecursoService recursos;
    @Autowired private ReservaService reservas;
    @Autowired private UsuarioRepository usuariosDb;
    @Autowired private RecursoRepository recursosDb;
    @Autowired private ReservaRepository reservasDb;
    @Autowired private PasswordEncoder encoder;

    private Long ana;
    private Long bruno;
    private Long sala;
    private Long projetor;
    private LocalDate amanha;

    @BeforeEach
    void preparar() {
        reservasDb.deleteAll();
        recursosDb.deleteAll();
        usuariosDb.findAll().stream()
                .filter(u -> !u.getMatricula().equals("TESTE-001"))
                .forEach(usuariosDb::delete);
        usuarios.cadastrar(usuario("Ana", "ana@exemplo.com", "A01", "senhaAna"));
        usuarios.cadastrar(usuario("Bruno", "bruno@exemplo.com", "B02", "senhaBruno"));
        ana = usuariosDb.findByMatricula("A01").orElseThrow().getId();
        bruno = usuariosDb.findByMatricula("B02").orElseThrow().getId();
        sala = criarRecurso("Sala", TipoRecurso.ESPACO);
        projetor = criarRecurso("Projetor", TipoRecurso.EQUIPAMENTO);
        amanha = LocalDate.now().plusDays(1);
    }

    @Test
    void rf01ValidaUnicidadeEPreservaSenhaNaEdicao() {
        String hash = usuariosDb.findById(ana).orElseThrow().getSenha();
        assertThat(hash).isNotEqualTo("senhaAna");
        assertThat(encoder.matches("senhaAna", hash)).isTrue();
        assertThat(usuarios.buscarPorId(ana).getSenha()).isNull();

        assertThatThrownBy(() -> usuarios.cadastrar(usuario("Outro", "novo@exemplo.com", "a01", "12345")))
                .hasMessageContaining("Matrícula já cadastrada");
        assertThatThrownBy(() -> usuarios.cadastrar(usuario("Outro", "ANA@EXEMPLO.COM", "X01", "12345")))
                .hasMessageContaining("E-mail já cadastrado");
        assertThatThrownBy(() -> usuarios.cadastrar(usuario("Outro", "novo@exemplo.com", "X01", "1234")))
                .hasMessageContaining("ao menos 5");
        assertThatThrownBy(() -> usuarios.atualizar(ana, usuario("Ana", "ana@exemplo.com", "B02", "")))
                .hasMessageContaining("Matrícula já cadastrada");

        usuarios.atualizar(ana, usuario("Ana Silva", "ana.silva@exemplo.com", "A01", ""));
        assertThat(usuariosDb.findById(ana).orElseThrow().getSenha()).isEqualTo(hash);
    }

    @Test
    void rf01eRf02ProtegemHistoricoMesmoAposCancelamento() {
        Long id = reservas.cadastrar(reserva(ana, sala, amanha, 9, 10));
        reservas.cancelar(id, "");
        assertThatThrownBy(() -> usuarios.remover(ana, bruno)).hasMessageContaining("histórico");
        assertThatThrownBy(() -> recursos.remover(sala)).hasMessageContaining("histórico");
        assertThatThrownBy(() -> usuarios.remover(bruno, bruno)).hasMessageContaining("própria conta");
        usuarios.remover(bruno, ana);
        recursos.remover(projetor);
        assertThat(usuariosDb.existsById(bruno)).isFalse();
        assertThat(recursosDb.existsById(projetor)).isFalse();
    }

    @Test
    void rf03eRf04ValidamHorariosConflitosEAgenda() {
        reservas.cadastrar(reserva(ana, sala, amanha, 11, 12));
        Long primeira = reservas.cadastrar(reserva(bruno, sala, amanha, 9, 11));
        reservas.cadastrar(reserva(ana, projetor, amanha, 9, 11));

        assertThatThrownBy(() -> reservas.cadastrar(reserva(ana, sala, amanha, 10, 12)))
                .hasMessageContaining("Já existe");
        assertThatThrownBy(() -> reservas.cadastrar(reserva(ana, sala, amanha, 7, 8)))
                .hasMessageContaining("08h e 18h");
        assertThatThrownBy(() -> reservas.cadastrar(reserva(ana, sala, amanha, 17, 19)))
                .hasMessageContaining("08h e 18h");
        assertThatThrownBy(() -> reservas.cadastrar(reserva(ana, sala, amanha, 15, 15)))
                .hasMessageContaining("intervalo crescente");
        assertThatThrownBy(() -> reservas.cadastrar(reserva(ana, sala, amanha.minusDays(2), 15, 16)))
                .hasMessageContaining("futuro");
        assertThatThrownBy(() -> reservas.cadastrar(reserva(-1L, sala, amanha, 15, 16)))
                .hasMessageContaining("Colaborador não encontrado");
        assertThatThrownBy(() -> reservas.cadastrar(reserva(ana, -1L, amanha, 15, 16)))
                .hasMessageContaining("Recurso não encontrado");
        assertThat(reservas.consultarAgenda(sala, amanha)).extracting(ReservaEntity::getHoraInicial)
                .containsExactly(LocalTime.of(9, 0), LocalTime.of(11, 0));
        assertThat(reservas.consultarAgenda(sala, amanha.plusDays(1))).isEmpty();

        reservas.cancelar(primeira, "Reunião adiada");
        assertThat(reservas.buscarPorId(primeira).getObservacaoCancelamento()).isEqualTo("Reunião adiada");
        assertThat(reservas.consultarAgenda(sala, amanha)).hasSize(1);
        reservas.cadastrar(reserva(ana, sala, amanha, 9, 11));
        assertThatThrownBy(() -> reservas.cancelar(primeira, "Alterar observação"))
                .hasMessageContaining("futuras e não canceladas");
    }

    @Test
    void rf04ImpedeCancelamentoDeReservaQueJaIniciou() {
        ReservaEntity antiga = new ReservaEntity();
        antiga.setColaborador(usuariosDb.findById(ana).orElseThrow());
        antiga.setRecurso(recursosDb.findById(sala).orElseThrow());
        antiga.setData(LocalDate.now().minusDays(1));
        antiga.setHoraInicial(LocalTime.of(9, 0));
        antiga.setHoraFinal(LocalTime.of(10, 0));
        Long id = reservasDb.saveAndFlush(antiga).getId();
        assertThatThrownBy(() -> reservas.cancelar(id, "")).hasMessageContaining("futuras");
        assertThat(reservas.buscarPorId(id).getDataCancelamento()).isNull();
    }

    @Test
    void rf04SomenteUmaReservaConcorrenteParaOMesmoHorario() throws Exception {
        CountDownLatch prontas = new CountDownLatch(2);
        CountDownLatch iniciar = new CountDownLatch(1);
        try (var executor = Executors.newFixedThreadPool(2)) {
            var primeira = executor.submit(() -> tentarReservar(ana, prontas, iniciar));
            var segunda = executor.submit(() -> tentarReservar(bruno, prontas, iniciar));
            try {
                assertThat(prontas.await(5, TimeUnit.SECONDS)).isTrue();
            } finally {
                iniciar.countDown();
            }
            assertThat(new boolean[] {primeira.get(15, TimeUnit.SECONDS), segunda.get(15, TimeUnit.SECONDS)})
                    .containsExactlyInAnyOrder(true, false);
        }
        assertThat(reservas.consultarAgenda(sala, amanha)).hasSize(1);
    }

    @Test
    void rf05LoginPorSessaoCsrfELogout() throws Exception {
        mvc.perform(get("/recursos")).andExpect(redirectedUrl("http://localhost/login"));
        mvc.perform(get("/login")).andExpect(status().isOk())
                .andExpect(content().string(containsString("name=\"_csrf\"")));
        mvc.perform(post("/login").with(csrf()).param("email", "ana@exemplo.com").param("password", "errada"))
                .andExpect(redirectedUrl("/login?error"));

        MockHttpSession sessao = entrar();
        mvc.perform(post("/recursos").session(sessao).param("descricao", "Bloqueado").param("tipo", "ESPACO"))
                .andExpect(status().isForbidden());
        mvc.perform(post("/logout").session(sessao).with(csrf())).andExpect(redirectedUrl("/login?logout"));
        assertThat(sessao.isInvalid()).isTrue();
    }

    @Test
    void rf01eRf02FormulariosUsamPutDeleteEValidacao() throws Exception {
        MockHttpSession sessao = entrar();
        mvc.perform(get("/usuarios").session(sessao)).andExpect(status().isOk());
        mvc.perform(get("/usuarios/editar/{id}", ana).session(sessao)).andExpect(status().isOk())
                .andExpect(content().string(containsString("value=\"PUT\"")));
        mvc.perform(post("/usuarios").session(sessao).with(csrf()).param("email", "invalido"))
                .andExpect(view().name("usuarios/formulario"))
                .andExpect(model().attributeHasFieldErrors("form", "nome", "matricula", "email"));
        mvc.perform(post("/usuarios/{id}", ana).session(sessao).with(csrf()).param("_method", "PUT")
                        .param("nome", "Ana Silva").param("email", "outro@exemplo.com").param("matricula", "A01"))
                .andExpect(redirectedUrl("/usuarios"));
        mvc.perform(post("/usuarios/{id}", usuariosDb.findByMatricula("TESTE-001").orElseThrow().getId())
                .session(sessao).with(csrf()).param("_method", "DELETE"))
                .andExpect(flash().attributeExists("erro"));
        mvc.perform(get("/recursos/novo").session(sessao)).andExpect(status().isOk());
        mvc.perform(post("/recursos").session(sessao).with(csrf()))
                .andExpect(model().attributeHasFieldErrors("form", "descricao", "tipo"));
        mvc.perform(post("/recursos/{id}", sala).session(sessao).with(csrf()).param("_method", "PUT")
                        .param("descricao", "Sala azul").param("tipo", "ESPACO"))
                .andExpect(redirectedUrl("/recursos"));
        assertThat(recursos.buscarPorId(sala).getDescricao()).isEqualTo("Sala azul");
        mvc.perform(post("/recursos/{id}", sala).session(sessao).with(csrf()).param("_method", "DELETE"))
                .andExpect(redirectedUrl("/recursos"));
        assertThat(recursosDb.existsById(sala)).isFalse();
    }

    @Test
    void rf03eRf04FluxoMvcReservaCancelamentoEAgenda() throws Exception {
        MockHttpSession sessao = entrar();
        mvc.perform(get("/reservas/nova").session(sessao)).andExpect(status().isOk());
        mvc.perform(post("/reservas").session(sessao).with(csrf()).param("data", "invalida"))
                .andExpect(model().attributeHasFieldErrors("form", "data", "horaInicial", "horaFinal"));
        String caminho = mvc.perform(post("/reservas").session(sessao).with(csrf())
                        .param("colaboradorId", bruno.toString()).param("recursoId", sala.toString())
                        .param("data", amanha.toString()).param("horaInicial", "09:00").param("horaFinal", "10:00"))
                .andExpect(status().is3xxRedirection()).andReturn().getResponse().getRedirectedUrl();
        assertThat(caminho).startsWith("/reservas/");
        mvc.perform(get(caminho).session(sessao)).andExpect(content().string(containsString("Bruno")));
        mvc.perform(get("/reservas").session(sessao)).andExpect(status().isOk());
        mvc.perform(get("/agenda").session(sessao).param("recursoId", sala.toString()).param("data", amanha.toString()))
                .andExpect(content().string(containsString("Bruno")));

        String cancelamento = caminho.replace("/reservas/", "/reservas/cancelar/");
        mvc.perform(get(cancelamento).session(sessao)).andExpect(status().isOk());
        mvc.perform(post(cancelamento).session(sessao).with(csrf()).param("_method", "PUT").param("observacao", "Teste"))
                .andExpect(redirectedUrl(caminho));
        mvc.perform(get("/agenda").session(sessao).param("recursoId", sala.toString()).param("data", amanha.toString()))
                .andExpect(content().string(containsString("O recurso está disponível das 08h às 18h.")));
    }

    @Test
    void rf07RankingContaReservasFuturasEDesempataPorDescricao() {
        Long quadro = criarRecurso("Quadro", TipoRecurso.EQUIPAMENTO);
        Long uma = reservas.cadastrar(reserva(ana, sala, amanha, 9, 10));
        Long duas = reservas.cadastrar(reserva(bruno, sala, amanha, 10, 11));
        reservas.cadastrar(reserva(ana, projetor, amanha, 9, 10));

        assertThat(recursos.obter()).extracting(RecursoDto::getId).containsExactly(sala, projetor, quadro);
        reservas.cancelar(duas, "");
        assertThat(recursos.obter()).extracting(RecursoDto::getId).containsExactly(projetor, sala, quadro);
        reservas.cancelar(uma, "");
        assertThat(recursos.obter()).extracting(RecursoDto::getId).containsExactly(projetor, quadro, sala);
    }

    @Test
    void selecaoLimitaRankingEReordenaOsGruposAposNovoUso() {
        Long mouse = criarRecurso("mouse", TipoRecurso.EQUIPAMENTO);
        for (int numero = 1; numero <= 10; numero++) {
            Long recurso = criarRecurso("Sala %02d".formatted(numero), TipoRecurso.ESPACO);
            reservas.cadastrar(reserva(ana, recurso, amanha, 9, 10));
        }
        Long primeira = reservas.cadastrar(reserva(ana, mouse, amanha, 9, 10));
        assertThat(recursos.obterParaSelecao().maisUsados()).hasSize(10);
        assertThat(recursos.obterParaSelecao().demais()).extracting(RecursoDto::getDescricao)
                .containsExactly("Projetor", "Sala", "Sala 10");

        reservas.cancelar(primeira, "");
        assertThat(recursos.obterParaSelecao().maisUsados()).extracting(RecursoDto::getDescricao)
                .hasSize(10).startsWith("Sala 01").endsWith("Sala 10");
        assertThat(recursos.obterParaSelecao().demais()).extracting(RecursoDto::getDescricao)
                .containsExactly("mouse", "Projetor", "Sala");
    }

    private boolean tentarReservar(Long usuario, CountDownLatch prontas, CountDownLatch iniciar)
            throws InterruptedException {
        prontas.countDown();
        if (!iniciar.await(5, TimeUnit.SECONDS)) {
            throw new IllegalStateException("A execução simultânea não começou.");
        }
        try {
            reservas.cadastrar(reserva(usuario, sala, amanha, 9, 10));
            return true;
        } catch (IllegalArgumentException e) {
            assertThat(e).hasMessageContaining("Já existe");
            return false;
        }
    }

    private MockHttpSession entrar() throws Exception {
        return (MockHttpSession) mvc.perform(post("/login").with(csrf())
                        .param("email", "teste@reservas.local").param("password", "SenhaInicial123"))
                .andExpect(redirectedUrl("/recursos")).andReturn().getRequest().getSession(false);
    }

    private Long criarRecurso(String descricao, TipoRecurso tipo) {
        RecursoDto dto = new RecursoDto();
        dto.setDescricao(descricao);
        dto.setTipo(tipo);
        recursos.cadastrar(dto);
        return recursos.obter().stream().filter(r -> r.getDescricao().equals(descricao)).findFirst().orElseThrow().getId();
    }

    private UsuarioDto usuario(String nome, String email, String matricula, String senha) {
        UsuarioDto dto = new UsuarioDto();
        dto.setNome(nome);
        dto.setEmail(email);
        dto.setMatricula(matricula);
        dto.setSenha(senha);
        return dto;
    }

    private ReservaDto reserva(Long usuario, Long recurso, LocalDate data, int inicio, int fim) {
        ReservaDto dto = new ReservaDto();
        dto.setColaboradorId(usuario);
        dto.setRecursoId(recurso);
        dto.setData(data);
        dto.setHoraInicial(LocalTime.of(inicio, 0));
        dto.setHoraFinal(LocalTime.of(fim, 0));
        return dto;
    }
}
