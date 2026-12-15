import java.sql.SQLException;
import java.util.List;

public interface CrudDAO<T> {
    int add(T item) throws SQLException, ClassNotFoundException;
    List<T> findAll() throws SQLException, ClassNotFoundException;
    boolean update(int id, T item) throws SQLException, ClassNotFoundException;
    boolean deleteById(int id) throws SQLException, ClassNotFoundException;
}
