package es.daw.ligapokemonapi.controller;

import es.daw.ligapokemonapi.dto.EntrenadorRequest;
import es.daw.ligapokemonapi.dto.EntrenadorResponse;
import es.daw.ligapokemonapi.dto.PokemonResponse;
import es.daw.ligapokemonapi.entity.Entrenador;
import es.daw.ligapokemonapi.mapper.EntrenadorMapper;
import es.daw.ligapokemonapi.mapper.PokemonMapper;
import es.daw.ligapokemonapi.service.EntrenadorService;
import es.daw.ligapokemonapi.service.PokemonService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/v1/entrenadores")
@RequiredArgsConstructor
public class EntrenadorRestController {

    private final EntrenadorService entrenadorService;
    private final EntrenadorMapper entrenadorMapper;
    private final PokemonService pokemonService;
    private final PokemonMapper pokemonMapper;

    @GetMapping
    public ResponseEntity<List<EntrenadorResponse>> listar() {
//        //Forma 1 Imperativa
//        List<EntrenadorResponse> respuesta = new ArrayList<>();
//
//        for (Entrenador entrenador : entrenadorService.listar()) {
//            respuesta.add(entrenadorMapper.toDto(entrenador));
//        }
//        return ResponseEntity.ok(respuesta);

        //Forma 2 declarativa:
        List<EntrenadorResponse> respuesta = new ArrayList<>();
        entrenadorService.listar().forEach(entrenador -> {
            respuesta.add(entrenadorMapper.toDto(entrenador));
        });
        return ResponseEntity.ok(respuesta);
        //return ResponseEntity.ok(entrenadorService.listar());// ← devolvemos la entidad
    }

    //FORMA 3 : DECLARATIVO FUNCIONAL
    /*
    * return ResponseEntity.ok(entrenadorService.listar().stream()
                .map(entrenadorMapper::toDto)
                .toList());
    * */

    //Es adecuado recibir un optional del servicio? o mejor directamente la entidad?

    @GetMapping("/{id}")
//    public ResponseEntity<EntrenadorResponse>buscarEntrenadorID(@PathVariable Long id){
//
//        return ResponseEntity.ok(entrenadorMapper.toDto(entrenadorService.buscarPorId(id).get()));
//    }
    public ResponseEntity<EntrenadorResponse>buscarEntrenadorID(@PathVariable Long id){

        return entrenadorService.buscarPorId(id)
                .map(entrenador -> ResponseEntity.ok(entrenadorMapper.toDto(entrenador)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/pokemon")
    public ResponseEntity<List<PokemonResponse>> listarPokemonPorIdEntrenador(@PathVariable("id") Long id){
        List<PokemonResponse> respuesta = new ArrayList<>();

        pokemonService.listarPorEntrenador(id).forEach(pokemon -> {;
            respuesta.add(pokemonMapper.toDto(pokemon));
        });

        return ResponseEntity.ok(respuesta);
    }

    @PostMapping()
    public  ResponseEntity<EntrenadorResponse> crear(@Valid @RequestBody EntrenadorRequest entrenadorRequest){
        //Entrenador entrenador = entrenadorMapper.toEntity(entrenadorRequest);
        Entrenador creado = entrenadorService.crear(entrenadorMapper.toEntity(entrenadorRequest));

        URI uri = ServletUriComponentsBuilder.fromCurrentRequest()   // http://localhost:8080/api/v1/entrenador
                .path("/{id}")                                       // .../entrenador/{id}
                .buildAndExpand(creado.getId())                   // .../entrenador/5
                .toUri();

        return ResponseEntity.ok(entrenadorMapper.toDto(creado));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EntrenadorResponse> update(@PathVariable ("id") Long id,
                                                         @Valid @RequestBody EntrenadorRequest entrenadorRequest){
        Entrenador entrenador = entrenadorService.actualizar(id, entrenadorRequest);

        return ResponseEntity.ok(entrenadorMapper.toDto(entrenador));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> darBaja(@PathVariable Long id) {
        entrenadorService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}