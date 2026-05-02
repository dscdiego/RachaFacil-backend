package com.rachafacil.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "arenas")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Arena {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private String localidade;

    @Column(nullable = false)
    private String logradouro;

    private String promocao;

    @Column(nullable = false)
    private Double precoBase;

    private Double rating;

    @Column(name = "total_avaliacoes")
    private Integer totalAvaliacoes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusArena status;

    @Column(name = "destaque")
    private Boolean destaque;

    @ElementCollection
    @CollectionTable(name = "arena_esportes", joinColumns = @JoinColumn(name = "arena_id"))
    @Column(name = "esporte")
    private List<String> esportes;

    @ElementCollection
    @CollectionTable(name = "arena_fotos", joinColumns = @JoinColumn(name = "arena_id"))
    @Column(name = "url_foto")
    private List<String> fotos;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "proprietario_id", nullable = false)
    private Usuario proprietario;

    @OneToMany(mappedBy = "arena", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<HorarioArena> horarios;

    @OneToMany(mappedBy = "arena", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Reserva> reservas;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @PrePersist
    public void prePersist() {
        this.criadoEm = LocalDateTime.now();
        if (this.status == null) this.status = StatusArena.EM_ANALISE;
        if (this.totalAvaliacoes == null) this.totalAvaliacoes = 0;
        if (this.rating == null) this.rating = 0.0;
    }
}
