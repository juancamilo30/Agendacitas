package modelo;

public class Persona {

    private int id;
    private String nombres;
    private String correo;
    private String telefono;

    // Constructor vacío
    public Persona() {
    }

    // Constructor sin id (para crear personas nuevas)
    public Persona(String nombres, String correo, String telefono) {
        this.nombres = nombres;
        this.correo = correo;
        this.telefono = telefono;
    }

    // Constructor completo (para personas que ya existen en la BD)
    public Persona(int id, String nombres, String correo, String telefono) {
        this.id = id;
        this.nombres = nombres;
        this.correo = correo;
        this.telefono = telefono;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
}