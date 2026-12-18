package dao;

public interface DAO<T> {
    void save(T obj);

    T load(int playerId);
}
