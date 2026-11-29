package br.edu.poo.m0041.dao;

import br.edu.poo.m0041.config.ConexaoBanco;
import br.edu.poo.m0041.exception.DaoException;
import br.edu.poo.m0041.exception.RegistroNaoEncontradoException;
import br.edu.poo.m0041.model.Endereco;
import br.edu.poo.m0041.model.Professor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ProfessorDAO implements CrudDAO<Professor> {

    private static final String SELECT = "SELECT id, nome, cpf, email, telefone, idioma_principal, "
            + "cep, logradouro, numero, bairro, cidade, uf FROM professor";

    @Override
    public void inserir(Professor p) {
        String sql = "INSERT INTO professor (nome, cpf, email, telefone, idioma_principal, cep, "
                + "logradouro, numero, bairro, cidade, uf) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection c = ConexaoBanco.getInstancia().abrir();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencher(ps, p);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) p.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            throw new DaoException("Erro ao inserir professor: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Professor> listar() {
        List<Professor> lista = new ArrayList<>();
        try (Connection c = ConexaoBanco.getInstancia().abrir();
             PreparedStatement ps = c.prepareStatement(SELECT + " ORDER BY nome");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            throw new DaoException("Erro ao listar professores: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public Professor buscarPorId(int id) throws RegistroNaoEncontradoException {
        try (Connection c = ConexaoBanco.getInstancia().abrir();
             PreparedStatement ps = c.prepareStatement(SELECT + " WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        } catch (SQLException e) {
            throw new DaoException("Erro ao buscar professor: " + e.getMessage(), e);
        }
        throw new RegistroNaoEncontradoException("Professor", id);
    }

    @Override
    public void atualizar(Professor p) throws RegistroNaoEncontradoException {
        String sql = "UPDATE professor SET nome=?, cpf=?, email=?, telefone=?, idioma_principal=?, cep=?, "
                + "logradouro=?, numero=?, bairro=?, cidade=?, uf=? WHERE id=?";
        try (Connection c = ConexaoBanco.getInstancia().abrir();
             PreparedStatement ps = c.prepareStatement(sql)) {
            preencher(ps, p);
            ps.setInt(12, p.getId());
            if (ps.executeUpdate() == 0) throw new RegistroNaoEncontradoException("Professor", p.getId());
        } catch (SQLException e) {
            throw new DaoException("Erro ao atualizar professor: " + e.getMessage(), e);
        }
    }

    @Override
    public void deletar(int id) throws RegistroNaoEncontradoException {
        try (Connection c = ConexaoBanco.getInstancia().abrir();
             PreparedStatement ps = c.prepareStatement("DELETE FROM professor WHERE id = ?")) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) throw new RegistroNaoEncontradoException("Professor", id);
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) {
                throw new DaoException("Este professor possui turmas vinculadas. Exclua ou reatribua as turmas antes.", e);
            }
            throw new DaoException("Erro ao excluir professor: " + e.getMessage(), e);
        }
    }

    /** Verifica se já existe outro professor com o mesmo CPF (ignorando o próprio registro). */
    public boolean existeCpf(String cpf, int idIgnorado) {
        try (Connection c = ConexaoBanco.getInstancia().abrir();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM professor WHERE cpf = ? AND id <> ?")) {
            ps.setString(1, cpf);
            ps.setInt(2, idIgnorado);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DaoException("Erro ao verificar CPF: " + e.getMessage(), e);
        }
    }

    private void preencher(PreparedStatement ps, Professor p) throws SQLException {
        Endereco e = p.getEndereco();
        ps.setString(1, p.getNome());
        ps.setString(2, p.getCpf());
        ps.setString(3, p.getEmail());
        ps.setString(4, p.getTelefone());
        ps.setString(5, p.getIdiomaPrincipal());
        ps.setString(6, e.getCep());
        ps.setString(7, e.getLogradouro());
        ps.setString(8, e.getNumero());
        ps.setString(9, e.getBairro());
        ps.setString(10, e.getCidade());
        ps.setString(11, e.getUf());
    }

    private Professor mapear(ResultSet rs) throws SQLException {
        Endereco e = new Endereco(rs.getString("cep"), rs.getString("logradouro"), rs.getString("numero"),
                rs.getString("bairro"), rs.getString("cidade"), rs.getString("uf"));
        Professor p = new Professor(rs.getString("nome"), rs.getString("cpf"), rs.getString("email"),
                rs.getString("telefone"), rs.getString("idioma_principal"), e);
        p.setId(rs.getInt("id"));
        return p;
    }
}
