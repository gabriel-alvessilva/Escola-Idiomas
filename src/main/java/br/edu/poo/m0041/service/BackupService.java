package br.edu.poo.m0041.service;

import br.edu.poo.m0041.model.Professor;
import br.edu.poo.m0041.model.Turma;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** SERIALIZAÇÃO: grava e lê objetos Java diretamente em arquivo binário (.ser). */
public class BackupService {

    public static final Path ARQUIVO = Path.of("backup", "escola.ser");

    public static class BackupDados implements Serializable {
        private static final long serialVersionUID = 1L;
        private final LocalDateTime criadoEm = LocalDateTime.now();
        private final ArrayList<Professor> professores;
        private final ArrayList<Turma> turmas;

        public BackupDados(List<Professor> professores, List<Turma> turmas) {
            this.professores = new ArrayList<>(professores);
            this.turmas = new ArrayList<>(turmas);
        }

        public LocalDateTime getCriadoEm() { return criadoEm; }
        public List<Professor> getProfessores() { return professores; }
        public List<Turma> getTurmas() { return turmas; }
    }

    public void exportar(List<Professor> professores, List<Turma> turmas) throws IOException {
        Files.createDirectories(ARQUIVO.getParent());
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(ARQUIVO.toFile()))) {
            out.writeObject(new BackupDados(professores, turmas));
        }
    }

    public BackupDados carregar() throws IOException, ClassNotFoundException {
        if (!Files.exists(ARQUIVO)) {
            throw new FileNotFoundException("Nenhum backup encontrado. Exporte um primeiro.");
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(ARQUIVO.toFile()))) {
            return (BackupDados) in.readObject();
        }
    }
}
