package cl.ipss.misionia.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.*;

@Entity
@Table(name = "practica_fortalecimiento", uniqueConstraints =
        @UniqueConstraint(columnNames = {"diagnostico_id", "ronda"}))
public class PracticaFortalecimiento {
    public static final int TOTAL_ACTIVIDADES = 4;
    public static final int PUNTOS_POR_ACIERTO = 25;

    public enum Nivel {
        INICIAL("Inicial"), INTERMEDIO("Intermedio"), AVANZADO("Avanzado"), EXPERTO("Experto");

        private final String etiqueta;

        Nivel(String etiqueta) { this.etiqueta = etiqueta; }
        public String getEtiqueta() { return etiqueta; }

        public static Nivel paraPorcentaje(int porcentaje) {
            if (porcentaje < 40) {
                return INICIAL;
            }
            if (porcentaje < 70) {
                return INTERMEDIO;
            }
            return porcentaje < 100 ? AVANZADO : EXPERTO;
        }
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "propietario_id", nullable = false)
    private Usuario propietario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "diagnostico_id", nullable = false)
    private IntentoDiagnostico diagnostico;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private Habilidad habilidad;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Nivel nivel;

    @Column(nullable = false)
    private int porcentajeInicial;

    @Column(nullable = false)
    private int ronda;

    @Column(nullable = false)
    private LocalDateTime fechaInicio = LocalDateTime.now();

    private LocalDateTime fechaFin;

    @Column(nullable = false)
    private int puntaje;

    @Column(nullable = false)
    private boolean insignia;

    @Lob
    @Column(nullable = false)
    private String actividadesJson;

    @ElementCollection
    @CollectionTable(name = "respuesta_fortalecimiento",
            joinColumns = @JoinColumn(name = "practica_id"))
    @OrderColumn(name = "orden")
    private List<RespuestaFortalecimiento> respuestas = new ArrayList<>();

    protected PracticaFortalecimiento() {}

    public PracticaFortalecimiento(Usuario propietario, IntentoDiagnostico diagnostico,
            Habilidad habilidad, int porcentajeInicial, Nivel nivel, int ronda, String actividadesJson) {
        this.propietario = propietario;
        this.diagnostico = diagnostico;
        this.habilidad = habilidad;
        this.porcentajeInicial = porcentajeInicial;
        this.nivel = nivel;
        this.ronda = ronda;
        this.actividadesJson = actividadesJson;
    }

    public UUID getId() { return id; }
    public IntentoDiagnostico getDiagnostico() { return diagnostico; }
    public Habilidad getHabilidad() { return habilidad; }
    public Nivel getNivel() { return nivel; }
    public int getPorcentajeInicial() { return porcentajeInicial; }
    public int getRonda() { return ronda; }
    public int getPuntaje() { return puntaje; }
    public boolean tieneInsignia() { return insignia; }
    public boolean estaCompletada() { return fechaFin != null; }
    public String getActividadesJson() { return actividadesJson; }
    public int cantidadRespondidas() { return respuestas.size(); }
    public RespuestaFortalecimiento ultimaRespuesta() { return respuestas.getLast(); }

    public void registrarRespuesta(String respuesta, boolean correcta) {
        respuestas.add(new RespuestaFortalecimiento(respuesta, correcta));
        if (correcta) {
            puntaje += PUNTOS_POR_ACIERTO;
        }
        if (respuestas.size() == TOTAL_ACTIVIDADES) {
            fechaFin = LocalDateTime.now();
            insignia = puntaje == TOTAL_ACTIVIDADES * PUNTOS_POR_ACIERTO;
        }
    }
}
