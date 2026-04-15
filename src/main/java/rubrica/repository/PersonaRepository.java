package rubrica.repository;

import rubrica.model.Persona;

import java.util.List;

/**
 * Contratto del Repository per la persistenza dei contatti (UNIT-011).
 *
 * L'interfaccia disaccoppia il Service dalla strategia di persistenza —
 * la stessa logica di business funziona con file flat (default) o JDBC (EX-05)
 * senza modifiche. RepositoryFactory seleziona l'implementazione a runtime
 * leggendo app.properties.
 *
 * loadAll() e saveAll() operano sull'intera collezione per semplicità:
 * la dimensione tipica di una rubrica personale non giustifica operazioni CRUD
 * a granularità riga sul filesystem.
 */
public interface PersonaRepository {

    void add(Persona p);

    void update(int index, Persona p);

    void delete(int index);

    List<Persona> findAll();

    void saveAll(List<Persona> persone);

    List<Persona> loadAll();
}
