package br.edu.poo.m0041.menu;

import br.edu.poo.m0041.dao.ProfessorDAO;
import br.edu.poo.m0041.dao.TurmaDAO;
import br.edu.poo.m0041.exception.DaoException;
import br.edu.poo.m0041.exception.RegistroNaoEncontradoException;
import br.edu.poo.m0041.model.Professor;
import br.edu.poo.m0041.model.Turma;
import br.edu.poo.m0041.model.TurmaOnline;
import br.edu.poo.m0041.model.TurmaPresencial;
import br.edu.poo.m0041.util.Entrada;
import br.edu.poo.m0041.util.Idiomas;
import br.edu.poo.m0041.util.Validador;

import java.math.BigDecimal;
import java.util.List;

public class TurmaMenu {

    private final TurmaDAO turmaDAO = new TurmaDAO();
    private final ProfessorDAO professorDAO = new ProfessorDAO();

    public void executar() {
        int opcao;
        do {
            System.out.println("\n===== TURMAS =====");
            System.out.println("1 - Cadastrar turma");
            System.out.println("2 - Listar todas as turmas");
            System.out.println("3 - Listar turmas de um professor");
            System.out.println("4 - Atualizar turma");
            System.out.println("5 - Excluir turma");
            System.out.println("0 - Voltar");
            opcao = Entrada.lerInt("Escolha", 0, 5);
            try {
                switch (opcao) {
                    case 1 -> cadastrar();
                    case 2 -> listar();
                    case 3 -> listarPorProfessor();
                    case 4 -> atualizar();
                    case 5 -> excluir();
                    default -> { }
                }
            } catch (RegistroNaoEncontradoException e) {
                System.out.println("[ERRO] " + e.getMessage());
            } catch (DaoException e) {
                System.out.println("[ERRO DE BANCO] " + e.getMessage());
            }
        } while (opcao != 0);
    }

    private void cadastrar() throws RegistroNaoEncontradoException {
        List<Professor> professores = professorDAO.listar();
        if (professores.isEmpty()) {
            System.out.println("[AVISO] Cadastre ao menos um professor antes de criar turmas.");
            return;
        }
        System.out.println("\n--- Nova turma ---");
        System.out.println("Professores disponíveis:");
        for (Professor p : professores) {
            System.out.println("  ID " + p.getId() + " - " + p.getNome() + " (" + p.getIdiomaPrincipal() + ")");
        }
        int professorId = Entrada.lerInt("ID do professor responsável", 1, Integer.MAX_VALUE);
        professorDAO.buscarPorId(professorId); // garante que existe

        String nome = Entrada.lerCampo("Nome da turma", Validador::texto);
        String idioma = Entrada.lerOpcao("Idioma", Idiomas.DISPONIVEIS);
        String nivel = Entrada.lerOpcao("Nível", Idiomas.NIVEIS);
        int capacidade = Entrada.lerInt("Capacidade (vagas, 1 a 100)", 1, 100);
        BigDecimal valorBase = Entrada.lerDecimal("Valor base da mensalidade (R$)", 0.01, 99999);
        String tipo = Entrada.lerOpcao("Tipo da turma", Idiomas.TIPOS_TURMA);

        Turma turma;
        if (tipo.equals("Presencial")) {
            String sala = Entrada.lerCampo("Sala", Validador::obrigatorio);
            BigDecimal taxa = Entrada.lerDecimal("Taxa de material (R$, 0 se não houver)", 0, 99999);
            turma = new TurmaPresencial(nome, idioma, nivel, capacidade, valorBase, professorId, sala, taxa);
        } else {
            String plataforma = Entrada.lerCampo("Plataforma (ex.: Google Meet)", Validador::obrigatorio);
            String link = Entrada.lerCampo("Link da aula", Validador::url);
            turma = new TurmaOnline(nome, idioma, nivel, capacidade, valorBase, professorId, plataforma, link);
        }
        turmaDAO.inserir(turma);
        System.out.println("Turma cadastrada com sucesso! ID = " + turma.getId());
        System.out.println("Mensalidade final: " + br.edu.poo.m0041.util.Formatador.dinheiro(turma.calcularMensalidade()));
    }

    private void listar() {
        List<Turma> lista = turmaDAO.listar();
        if (lista.isEmpty()) {
            System.out.println("Nenhuma turma cadastrada.");
            return;
        }
        System.out.println("\n--- Turmas (" + lista.size() + ") ---");
        for (Turma t : lista) {
            System.out.println(t.paraTexto()); // POLIMORFISMO: cada tipo calcula a mensalidade do seu jeito
        }
    }

    private void listarPorProfessor() throws RegistroNaoEncontradoException {
        int id = Entrada.lerInt("ID do professor", 1, Integer.MAX_VALUE);
        Professor p = professorDAO.buscarPorId(id);
        List<Turma> lista = turmaDAO.listarPorProfessor(id);
        System.out.println("Turmas de " + p.getNome() + ": " + lista.size());
        for (Turma t : lista) {
            System.out.println(t.paraTexto());
        }
    }

    private void atualizar() throws RegistroNaoEncontradoException {
        int id = Entrada.lerInt("ID da turma a atualizar", 1, Integer.MAX_VALUE);
        Turma t = turmaDAO.buscarPorId(id);
        System.out.println("Dados atuais:\n" + t.paraTexto());
        System.out.println("(Pressione Enter para manter o valor atual. O tipo da turma não pode ser alterado.)");

        t.setNome(Entrada.lerCampoOuManter("Nome", t.getNome(), Validador::texto));
        t.setIdioma(Entrada.lerOpcaoOuManter("Idioma", Idiomas.DISPONIVEIS, t.getIdioma()));
        t.setNivel(Entrada.lerOpcaoOuManter("Nível", Idiomas.NIVEIS, t.getNivel()));
        t.setCapacidade(Entrada.lerIntOuManter("Capacidade", t.getCapacidade(), 1, 100));
        t.setValorBase(Entrada.lerDecimalOuManter("Valor base (R$)", t.getValorBase(), 0.01, 99999));

        int novoProfessor = Entrada.lerIntOuManter("ID do professor", t.getProfessorId(), 1, Integer.MAX_VALUE);
        if (novoProfessor != t.getProfessorId()) {
            professorDAO.buscarPorId(novoProfessor); // lança exceção se não existir
            t.setProfessorId(novoProfessor);
        }

        if (t instanceof TurmaPresencial p) {
            p.setSala(Entrada.lerCampoOuManter("Sala", p.getSala(), Validador::obrigatorio));
            p.setTaxaMaterial(Entrada.lerDecimalOuManter("Taxa de material (R$)", p.getTaxaMaterial(), 0, 99999));
        } else if (t instanceof TurmaOnline o) {
            o.setPlataforma(Entrada.lerCampoOuManter("Plataforma", o.getPlataforma(), Validador::obrigatorio));
            o.setLinkAula(Entrada.lerCampoOuManter("Link da aula", o.getLinkAula(), Validador::url));
        }
        turmaDAO.atualizar(t);
        System.out.println("Turma atualizada com sucesso!");
    }

    private void excluir() throws RegistroNaoEncontradoException {
        int id = Entrada.lerInt("ID da turma a excluir", 1, Integer.MAX_VALUE);
        Turma t = turmaDAO.buscarPorId(id);
        System.out.println(t.paraTexto());
        if (Entrada.confirmar("Confirma a exclusão?")) {
            turmaDAO.deletar(id);
            System.out.println("Turma excluída.");
        } else {
            System.out.println("Operação cancelada.");
        }
    }
}
