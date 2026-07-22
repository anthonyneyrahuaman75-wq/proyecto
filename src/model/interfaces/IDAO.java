package model.interfaces;
import java.util.List;
public interface IDAO<T> {
    boolean insertar(T obj);
    boolean actualizar(T obj);
    boolean eliminar(int id);
    T buscarPorId(int id);
    List<T> listarTodos();
}