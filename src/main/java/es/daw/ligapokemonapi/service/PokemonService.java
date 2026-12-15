package es.daw.ligapokemonapi.service;

import es.daw.ligapokemonapi.entity.Entrenador;
import es.daw.ligapokemonapi.entity.Pokemon;
import es.daw.ligapokemonapi.exception.RecursoNoEncontradoException;
import es.daw.ligapokemonapi.repository.EntrenadorRepository;
import es.daw.ligapokemonapi.repository.PokemonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PokemonService {

    private final PokemonRepository pokemonRepository;
    private final EntrenadorRepository entrenadorRepository;

    public List<Pokemon> listar() {
        return pokemonRepository.findAll();
    }

    public Pokemon buscarPorId(Long id) {
        return pokemonRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el Pokémon con id " + id));
    }

    public List<Pokemon>listarPorEntrenador(Long entrenadorId){
        //Reglas de negocio y validaciones
        //1.Comprobar que el id del entrenador existe
        if (!entrenadorRepository.existsById(entrenadorId)){
            throw new RecursoNoEncontradoException("No existe el entrenador con id " + entrenadorId);
        }
        //2.Obtener del repositorio
        return pokemonRepository.findByEntrenadorId(entrenadorId);
    }

    public Pokemon capturar(Pokemon pokemon, Long entrenadorId) {
        Entrenador entrenador = entrenadorRepository.findById(entrenadorId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el entrenador con id " + entrenadorId));

        pokemon.setFechaCaptura(LocalDate.now());
        entrenador.addPokemon(pokemon);              // helper del paso 2.5
        //entrenador.getPokemon().add(pokemon);  // El id falla porque entrenador_id es not null.
        //pokemon.setEntrenador(entrenador);    // Para añadir el pokemon al entrenador para que no falle.
        return pokemonRepository.save(pokemon);
    }

    public Pokemon entrenar(Long id, String apodo, Integer nivel) {
        Pokemon pokemon = buscarPorId(id);           // 404 si no existe (paso 5)
        pokemon.setApodo(apodo);
        pokemon.setNivel(nivel);
        return pokemonRepository.save(pokemon);
    }

    public void liberar(Long id) {
        Pokemon pokemon = buscarPorId(id);           // 404 si no existe (paso 5)
        pokemonRepository.delete(pokemon);
    }
}
