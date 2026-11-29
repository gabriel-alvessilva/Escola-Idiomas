package br.edu.poo.m0041.menu;

import br.edu.poo.m0041.dao.ProfessorDAO;
import br.edu.poo.m0041.dao.TurmaDAO;
import br.edu.poo.m0041.exception.CepInvalidoException;
import br.edu.poo.m0041.exception.DaoException;
import br.edu.poo.m0041.exception.RegistroNaoEncontradoException;
import br.edu.poo.m0041.model.Endereco;
import br.edu.poo.m0041.model.Professor;
import br.edu.poo.m0041.model.Turma;
import br.edu.poo.m0041.service.BuscaCepTask;
import br.edu.poo.m0041.service.ViaCepService;
import br.edu.poo.m0041.util.Entrada;
import br.edu.poo.m0041.util.Idiomas;
import br.edu.poo.m0041.util.Validador;

import java.util.List;

public class ProfessorMenu {

    private final ProfessorDAO professorDAO = new ProfessorDAO();
    private final TurmaDAO turmaDAO = new TurmaDAO();
    private final ViaCepService viaCep = new ViaCepService();

    public void executar() {
        int opcao;
        do {
            System.out.println("\n===== PROFESSORES =====");
            System.out.println("1 - Cadastrar professor");
            System.out.println("2 - Listar professores");
            System.out.println("3 - Buscar professor por ID (com suas turmas)");
            System.out.println("4 - Atualizar professor");
            System.out.println("5 - Excluir professor");
            System.out.println("0 - Voltar");
            opcao = Entrada.lerInt("Escolha", 0, 5);
            try {
                switch (opcao) {
                    case 1 -> cadastrar();
                    case 2 -> listar();
                    case 3 -> buscar();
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

    private void cadastrar() {
        System.out.println("\n--- Novo professor ---");
        String nome = Entrada.lerCampo("Nome completo", Validador::nome);
        String cpf = lerCpfUnico(0, null);
        String email = Entrada.lerCampo("E-mail", Validador::email);
        String telefone = Entrada.lerCampo("Telefone com DDD", Validador::telefone);
        String idioma = Entrada.lerOpcao("Idioma principal", Idiomas.DISPONIVEIS);
        Endereco endereco = lerEndereco(null);

        Professor p = new Professor(nome, cpf, email, telefone, idioma, endereco);
        professorDAO.inserir(p);
        System.out.println("Professor cadastrado com sucesso! ID = " + p.getId());
    }

    private void listar() {
        List<Professor> lista = professorDAO.listar();
        if (lista.isEmpty()) {
            System.out.println("Nenhum professor cadastrado.");
            return;
        }
        System.out.println("\n--- Professores (" + lista.size() + ") ---");
        for (Professor p : lista) {
            System.out.println(p.paraTexto());
        }
    }

    private void buscar() throws RegistroNaoEncontradoException {
        int id = Entrada.lerInt("ID do professor", 1, Integer.MAX_VALUE);
        Professor p = professorDAO.buscarPorId(id);
        System.out.println(p.paraTexto());
        List<Turma> turmas = turmaDAO.listarPorProfessor(id);
        if (turmas.isEmpty()) {
            System.out.println("  (sem turmas vinculadas)");
        } else {
            System.out.println("  Turmas deste professor:");
            for (Turma t : turmas) {
                System.out.println("  - " + t.paraTexto());
            }
        }
    }

    private void atualizar() throws RegistroNaoEncontradoException {
        int id = Entrada.lerInt("ID do professor a atualizar", 1, Integer.MAX_VALUE);
        Professor p = professorDAO.buscarPorId(id);
        System.out.println("Dados atuais:\n" + p.paraTexto());
        System.out.println("(Pressione Enter para manter o valor atual)");

        p.setNome(Entrada.lerCampoOuManter("Nome", p.getNome(), Validador::nome));
        p.setCpf(lerCpfUnico(p.getId(), p.getCpf()));
        p.setEmail(Entrada.lerCampoOuManter("E-mail", p.getEmail(), Validador::email));
        p.setTelefone(Entrada.lerCampoOuManter("Telefone", p.getTelefone(), Validador::telefone));
        p.setIdiomaPrincipal(Entrada.lerOpcaoOuManter("Idioma principal", Idiomas.DISPONIVEIS, p.getIdiomaPrincipal()));
        p.setEndereco(lerEndereco(p.getEndereco()));

        professorDAO.atualizar(p);
        System.out.println("Professor atualizado com sucesso!");
    }

    private void excluir() throws RegistroNaoEncontradoException {
        int id = Entrada.lerInt("ID do professor a excluir", 1, Integer.MAX_VALUE);
        Professor p = professorDAO.buscarPorId(id);
        System.out.println(p.paraTexto());
        int qtd = turmaDAO.contarPorProfessor(id);
        if (qtd > 0) {
            System.out.println("[ERRO] Este professor tem " + qtd + " turma(s). Exclua ou reatribua as turmas primeiro.");
            return;
        }
        if (Entrada.confirmar("Confirma a exclusão?")) {
            professorDAO.deletar(id);
            System.out.println("Professor excluído.");
        } else {
            System.out.println("Operação cancelada.");
        }
    }

    /** Lê o CPF e garante que não existe outro professor com o mesmo número. */
    private String lerCpfUnico(int idIgnorado, String atual) {
        while (true) {
            String cpf = (atual == null)
                    ? Entrada.lerCampo("CPF", Validador::cpf)
                    : Entrada.lerCampoOuManter("CPF", atual, Validador::cpf);
            if (professorDAO.existeCpf(cpf, idIgnorado)) {
                System.out.println("  [ERRO] Já existe um professor com este CPF.");
                atual = null;
            } else {
                return cpf;
            }
        }
    }

    private Endereco lerEndereco(Endereco atual) {
        String cep = (atual == null)
                ? Entrada.lerCampo("CEP (8 dígitos)", Validador::cep)
                : Entrada.lerCampoOuManter("CEP", atual.getCep(), Validador::cep);

        Endereco endereco;
        if (atual != null && cep.equals(atual.getCep())) {
            endereco = atual;
        } else {
            endereco = obterEndereco(cep);
            while (endereco == null) {
                cep = Entrada.lerCampo("Informe outro CEP", Validador::cep);
                endereco = obterEndereco(cep);
            }
        }
        String numero = (atual == null)
                ? Entrada.lerCampo("Número", Validador::obrigatorio)
                : Entrada.lerCampoOuManter("Número", atual.getNumero(), Validador::obrigatorio);
        endereco.setNumero(numero);
        return endereco;
    }

    /** Consulta a ViaCEP numa Thread. Retorna null se o CEP não existe; digitação manual se a API estiver fora. */
    private Endereco obterEndereco(String cep) {
        BuscaCepTask tarefa = new BuscaCepTask(viaCep, cep);
        Thread thread = new Thread(tarefa, "busca-cep");
        thread.start();

        System.out.print("Buscando CEP");
        try {
            while (thread.isAlive()) {
                System.out.print(".");
                thread.join(400);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        System.out.println();

        if (tarefa.getResultado() != null) {
            Endereco e = tarefa.getResultado();
            System.out.println("Cidade encontrada: " + e.getCidade() + "/" + e.getUf());
            // Cidades pequenas têm CEP único: a API devolve rua e bairro vazios
            if (e.getLogradouro().isBlank()) {
                e.setLogradouro(Entrada.lerCampo("Logradouro (a API não informou)", Validador::obrigatorio));
            }
            if (e.getBairro().isBlank()) {
                e.setBairro(Entrada.lerCampo("Bairro (a API não informou)", Validador::obrigatorio));
            }
            return e;
        }
        if (tarefa.getErro() instanceof CepInvalidoException) {
            System.out.println("[ERRO] " + tarefa.getErro().getMessage());
            return null;
        }
        String motivo = tarefa.getErro().getMessage() != null
                ? tarefa.getErro().getMessage() : tarefa.getErro().getClass().getSimpleName();
        System.out.println("[AVISO] Não foi possível consultar a ViaCEP após " + tarefa.getTentativas()
                + " tentativa(s) (" + motivo + ").");
        System.out.println("Informe o endereço manualmente:");
        Endereco e = new Endereco();
        e.setCep(cep);
        e.setLogradouro(Entrada.lerCampo("Logradouro", Validador::obrigatorio));
        e.setBairro(Entrada.lerCampo("Bairro", Validador::obrigatorio));
        e.setCidade(Entrada.lerCampo("Cidade", Validador::obrigatorio));
        e.setUf(Entrada.lerCampo("UF", Validador::uf));
        return e;
    }
}
