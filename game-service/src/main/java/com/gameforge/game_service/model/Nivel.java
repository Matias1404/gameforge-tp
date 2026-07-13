package com.gameforge.game_service.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "nivel")
@Getter
@Setter
@NoArgsConstructor
public class Nivel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String nombre;

    @Column(name = "cantidad_desafios", nullable = false)
    private Integer cantidadDesafios;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "juego_id", nullable = false)
    private Juego juego;

    @Column(name = "tester_id", nullable = false)
    private Long testerId;

    @OneToMany(mappedBy = "nivel", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<NivelDisenador> disenadores = new ArrayList<>();

    public Nivel(String nombre, Integer cantidadDesafios, Long testerId) {
        this.nombre = nombre;
        this.cantidadDesafios = cantidadDesafios;
        this.testerId = testerId;
    }

    public void agregarDisenador(Long disenadorId) {
        boolean yaEsta = disenadores.stream()
                .anyMatch(d -> d.getDisenadorId().equals(disenadorId));
        if (!yaEsta) {
            disenadores.add(new NivelDisenador(this, disenadorId));
        }
    }

    public void quitarDisenador(Long disenadorId) {
        disenadores.removeIf(d -> d.getDisenadorId().equals(disenadorId));
    }
}
