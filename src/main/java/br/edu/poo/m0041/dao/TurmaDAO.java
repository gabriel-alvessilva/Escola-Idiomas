package br.edu.poo.m0041.dao;

import br.edu.poo.m0041.config.ConexaoBanco;
import br.edu.poo.m0041.exception.DaoException;
import br.edu.poo.m0041.exception.RegistroNaoEncontradoException;
import br.edu.poo.m0041.model.Turma;
import br.edu.poo.m0041.model.TurmaOnline;
import br.edu.poo.m0041.model.TurmaPresencial;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class TurmaDAO implements CrudDAO<Turma> {

    private static final String SELECT = "SELECT t.id, t.nome, t.idioma, t.nivel, t.capacidade, t.valor_base, "
            + "t.tipo, t.sala, t.taxa_material, t.plataforma, t.link_aula, t.professor_id, "
            + "p.nome AS professor_nome FROM turma t INNER JOIN professor p ON p.id = t.professor_id";

    @Override
    public void inserir(Turma t) {
        String sql = "INSERT INTO turma (nome, idioma, nivel, capacidade, valor_base, tipo, sala, "
                + "taxa_material, plataforma, link_aula, professor_id) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection c = ConexaoBanco.getInstancia().abrir();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencher(ps, t);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) t.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            throw new DaoException("Erro ao inserir turma: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Turma> listar() {
        return consultar(SELECT + " ORDER BY t.nome", 0);
    }

    /** Lista as turmas de um professor (a relação 1:N em ação). */
    public List<Turma> listarPorProfessor(int professorId) {
        return consultar(SELECT + " WHERE t.professor_id = ? ORDER BY t.nome", professorId);
    }

    @Override
    public Turma buscarPorId(int id) throws RegistroNaoEncontradoException {
        List<Turma> lista = consultar(SELECT + " WHERE t.id = ?", id);
        if (lista.isEmpty()) throw new RegistroNaoEncontradoException("Turma", id);
        return lista.get(0);
    }

    @Override
    public void atualizar(Turma t) throws RegistroNaoEncontradoException {
        String sql = "UPDATE turma SET nome=?, idioma=?, nivel=?, capacidade=?, valor_base=?, tipo=?, sala=?, "
                + "taxa_material=?, plataforma=?, link_aula=?, professor_id=? WHERE id=?";
        try (Connection c = ConexaoBanco.getInstancia().abrir();
             PreparedStatement ps = c.prepareStatement(sql)) {
            preencher(ps, t);
            ps.setInt(12, t.getId());
            if (ps.executeUpdate() == 0) throw new RegistroNaoEncontradoException("Turma", t.getId());
        } catch (SQLException e) {
            throw new DaoException("Erro ao atualizar turma: " + e.getMessage(), e);
        }
    }

    @Override
    public void deletar(int id) throws RegistroNaoEncontradoException {
        try (Connection c = ConexaoBanco.getInstancia().abrir();
             PreparedStatement ps = c.prepareStatement("DELETE FROM turma WHERE id = ?")) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) throw new RegistroNaoEncontradoException("Turma", id);
        } catch (SQLException e) {
            throw new DaoException("Erro ao excluir turma: " + e.getMessage(), e);
        }
    }

    public int contarPorProfessor(int professorId) {
        try (Connection c = ConexaoBanco.getInstancia().abrir();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM turma WHERE professor_id = ?")) {
            ps.setInt(1, professorId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DaoException("Erro ao contar turmas: " + e.getMessage(), e);
        }
    }

    private List<Turma> consultar(String sql, int parametro) {
        List<Turma> lista = new ArrayList<>();
        try (Connection c = ConexaoBanco.getInstancia().abrir();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (sql.contains("?")) ps.setInt(1, parametro);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new DaoException("Erro ao consultar turmas: " + e.getMessage(), e);
        }
        return lista;
    }

    private void preencher(PreparedStatement ps, Turma t) throws SQLException {
        ps.setString(1, t.getNome());
        ps.setString(2, t.getIdioma());
        ps.setString(3, t.getNivel());
        ps.setInt(4, t.getCapacidade());
        ps.setBigDecimal(5, t.getValorBase());
        ps.setString(6, t.getTipo());
        if (t instanceof TurmaPresencial p) {
            ps.setString(7, p.getSala());
            ps.setBigDecimal(8, p.getTaxaMaterial());
            ps.setNull(9, Types.VARCHAR);
            ps.setNull(10, Types.VARCHAR);
        } else if (t instanceof TurmaOnline o) {
            ps.setNull(7, Types.VARCHAR);
            ps.setNull(8, Types.DECIMAL);
            ps.setString(9, o.getPlataforma());
            ps.setString(10, o.getLinkAula());
        }
        ps.setInt(11, t.getProfessorId());
    }

    private Turma mapear(ResultSet rs) throws SQLException {
        String nome = rs.getString("nome");
        String idioma = rs.getString("idioma");
        String nivel = rs.getString("nivel");
        int capacidade = rs.getInt("capacidade");
        BigDecimal valor = rs.getBigDecimal("valor_base");
        int professorId = rs.getInt("professor_id");

        Turma t;
        if (TurmaPresencial.TIPO.equals(rs.getString("tipo"))) {
            t = new TurmaPresencial(nome, idioma, nivel, capacidade, valor, professorId,
                    rs.getString("sala"), rs.getBigDecimal("taxa_material"));
        } else {
            t = new TurmaOnline(nome, idioma, nivel, capacidade, valor, professorId,
                    rs.getString("plataforma"), rs.getString("link_aula"));
        }
        t.setId(rs.getInt("id"));
        t.setProfessorNome(rs.getString("professor_nome"));
        return t;
    }
}
