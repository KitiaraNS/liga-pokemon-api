package es.daw.ligapokemonapi.service;

import es.daw.ligapokemonapi.dto.EntrenadorRequest;
import es.daw.ligapokemonapi.entity.Entrenador;
import es.daw.ligapokemonapi.exception.ConflictoException;
import es.daw.ligapokemonapi.exception.RecursoNoEncontradoException;
import es.daw.ligapokemonapi.repository.EntrenadorRepository;
import es.daw.ligapokemonapi.repository.PokemonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class EntrenadorService {

    private final EntrenadorRepository entrenadorRepository;
    private final PokemonRepository pokemonRepository;

    public List<Entrenador> listar() {
        return entrenadorRepository.findAll();
    }

    public Entrenador buscarPorId(Long id){
        return entrenadorRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el entrenador con id " + id));
    }

    public Entrenador crear(Entrenador entrenador){
        //Regla de negocio: no se puede crear un entrenador con el mismo nombre
        //Usa ConflictoException
        if (entrenadorRepository.existsByNombre(entrenador.getNombre())) {
            throw new ConflictoException("El nombre existe en el sistema, escoge otro");
        }

        return entrenadorRepository.save(entrenador);
    }

    public Entrenador actualizar(Long id, EntrenadorRequest entrenadorRequest){
        Entrenador entrenador = buscarPorId(id);
        entrenador.setNombre(entrenadorRequest.nombre().trim());
        entrenador.setCiudad(entrenadorRequest.ciudad().trim());

        return entrenadorRepository.save(entrenador);
    }

    public void eliminar(Long id) {
        Entrenador entrenador = buscarPorId(id);

        if (pokemonRepository.existsByEntrenadorId(id)) {
            throw new ConflictoException("Aun tienes pokemons, no puedes borrar al entrenador " + entrenador.getNombre());
        }
        // 404 si no existe (paso 5)
        entrenadorRepository.delete(entrenador);
    }
}