package br.edu.poo.m0041;

import br.edu.poo.m0041.config.DatabaseInitializer;
import br.edu.poo.m0041.config.Env;
import br.edu.poo.m0041.dao.ProfessorDAO;
import br.edu.poo.m0041.dao.TurmaDAO;
import br.edu.poo.m0041.exception.DaoException;
import br.edu.poo.m0041.menu.ProfessorMenu;
import br.edu.poo.m0041.menu.TurmaMenu;
import br.edu.poo.m0041.model.Exportavel;
import br.edu.poo.m0041.service.BackupService;
import br.edu.poo.m0041.util.Entrada;
import br.edu.poo.m0041.util.Escola;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/** Firelink - Escola de Idiomas: CRUD Professor (1) : Turma (N) com MySQL, JDBC e ViaCEP. */
public class Main {

    public static void main(String[] args) {
        // Evita atrasos de rede em computadores onde o IPv6 não responde
        System.setProperty("java.net.preferIPv4Stack", "true");
        System.out.println("==============================================");
        System.out.println("  " + Escola.NOME.toUpperCase());
        System.out.println("  Projeto POO - Matrícula " + Escola.MATRICULA);
        System.out.println("==============================================");
        try {
            String arquivo = Env.carregar();
            System.out.println("Configuração carregada de: " + arquivo);
            DatabaseInitializer.inicializar();
            System.out.println("Banco de dados pronto.");
        } catch (IOException | IllegalStateException | DaoException e) {
            System.out.println("[ERRO] Não foi possível iniciar: " + e.getMessage());
            return;
        }

        ProfessorMenu professorMenu = new ProfessorMenu();
        TurmaMenu turmaMenu = new TurmaMenu();
        BackupService backup = new BackupService();

        try {
            int opcao;
            do {
                System.out.println("\n########## " + Escola.NOME.toUpperCase() + " ##########");
                System.out.println("1 - Professores");
                System.out.println("2 - Turmas");
                System.out.println("3 - Exportar backup (serialização)");
                System.out.println("4 - Ler backup");
                System.out.println("0 - Sair");
                opcao = Entrada.lerInt("Escolha", 0, 4);
                try {
                    switch (opcao) {
                        case 1 -> professorMenu.executar();
                        case 2 -> turmaMenu.executar();
                        case 3 -> exportar(backup);
                        case 4 -> lerBackup(backup);
                        default -> System.out.println("Até logo!");
                    }
                } catch (DaoException e) {
                    System.out.println("[ERRO DE BANCO] " + e.getMessage());
                }
            } while (opcao != 0);
        } catch (NoSuchElementException e) {
            System.out.println("\nEntrada encerrada. Até logo!");
        }
    }

    private static void exportar(BackupService backup) {
        try {
            var professores = new ProfessorDAO().listar();
            var turmas = new TurmaDAO().listar();
            backup.exportar(professores, turmas);
            System.out.println("Backup salvo em " + BackupService.ARQUIVO + " (" + professores.size()
                    + " professor(es), " + turmas.size() + " turma(s)).");
        } catch (IOException e) {
            System.out.println("[ERRO] Falha ao gravar o backup: " + e.getMessage());
        }
    }

    private static void lerBackup(BackupService backup) {
        try {
            BackupService.BackupDados dados = backup.carregar();
            System.out.println("Backup criado em: " + dados.getCriadoEm());
            List<Exportavel> itens = new ArrayList<>(dados.getProfessores());
            itens.addAll(dados.getTurmas()); // INTERFACE: professores e turmas tratados do mesmo jeito
            if (itens.isEmpty()) {
                System.out.println("(backup vazio)");
            }
            for (Exportavel item : itens) {
                System.out.println(item.paraTexto());
            }
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("[ERRO] Não foi possível ler o backup: " + e.getMessage());
        }
    }
}
