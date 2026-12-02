package dao;

import java.sql.SQLException;
import java.util.List;

public interface DAO<T, K> {
    int cadastrar(T objeto) throws SQLException;
    List<T> buscarTodos() throws SQLException;
    T buscarPorCodigo(K codigo) throws SQLException;
    int atualizar(T objeto) throws SQLException;
    int excluir(K codigo) throws SQLException;
}