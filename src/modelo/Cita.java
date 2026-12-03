package modelo;

public class Cita {

    private int id;
    private int personaId;
    private String nombrePersona;   // solo para mostrar en la tabla
    private String fecha;           // formato yyyy-MM-dd
    private String hora;            // formato HH:mm
    private String motivo;
    private String estado;          // Pendiente, Confirmada, Completada, Cancelada

    public Cita() {
    }

    // Para crear una cita nueva (sin id)
    public Cita(int personaId, String fecha, String hora, String motivo, String estado) {
        this.personaId = personaId;
        this.fecha = fecha;
        this.hora = hora;
        this.motivo = motivo;
        this.estado = estado;
    }

    // Para una cita que ya existe (con id)
    public Cita(int id, int personaId, String fecha, String hora, String motivo, String estado) {
        this.id = id;
        this.personaId = personaId;
        this.fecha = fecha;
        this.hora = hora;
        this.motivo = motivo;
        this.estado = estado;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getPersonaId() { return personaId; }
    public void setPersonaId(int personaId) { this.personaId = personaId; }

    public String getNombrePersona() { return nombrePersona; }
    public void setNombrePersona(String nombrePersona) { this.nombrePersona = nombrePersona; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }

    public String getHora() { return hora; }
    public void setHora(String hora) { this.hora = hora; }

    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}