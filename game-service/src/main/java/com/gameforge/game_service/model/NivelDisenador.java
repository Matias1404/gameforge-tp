package com.gameforge.game_service.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "nivel_disenador",
        uniqueConstraints = @UniqueConstraint(name = "uk_nivel_disenador", columnNames = {"nivel_id", "disenador_id"}))
@Getter
@Setter
@NoArgsConstructor
public class NivelDisenador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "nivel_id", nullable = false)
    private Nivel nivel;

    @Column(name = "disenador_id", nullable = false)
    private Long disenadorId;

    public NivelDisenador(Nivel nivel, Long disenadorId) {
        this.nivel = nivel;
        this.disenadorId = disenadorId;
    }
}
