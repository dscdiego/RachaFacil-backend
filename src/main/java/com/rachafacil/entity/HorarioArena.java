package com.rachafacil.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "horarios_arena")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class HorarioArena {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String hora;

    @Column(nullable = false)
    private Double preco;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusHorario status;

    @ElementCollection
    @CollectionTable(name = "horario_dias", joinColumns = @JoinColumn(name = "horario_id"))
    @Column(name = "dia")
    private java.util.List<String> dias;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "arena_id", nullable = false)
    private Arena arena;

    @PrePersist
    public void prePersist() {
        if (this.status == null) this.status = StatusHorario.DISPONIVEL;
    }
}
