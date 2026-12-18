package dao;

/** Interface DAO umum (kontrak Anggota 3). */
public interface DAO<T> {
    void save(T obj);

    T load(int playerId);
}
