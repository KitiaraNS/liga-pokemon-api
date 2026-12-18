package es.daw.ligapokemonapi.repository;

import es.daw.ligapokemonapi.entity.Entrenador;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EntrenadorRepository extends JpaRepository<Entrenador, Long> {
    //Usar consulta derivada para buscar un entrenador por nombre
    //public abstract, todos. No se pone.
    //boolean existsByNombre
    boolean existsByNombre(String nombre);
}
