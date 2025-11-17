package servicio;


import modelo.*;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

public class ClubDeportivo  {

    //Conexion a la base de datos
    private Connection conexion;
    ArrayList<Socio> socios = new ArrayList<>();
    ArrayList<Pista> pistas = new ArrayList<>();
    ArrayList<Reserva> reservas = new ArrayList<>();

    public ClubDeportivo() throws SQLException {
        conexion = DriverManager.getConnection("jdbc:mysql://localhost:3307/club_dama", "root", "04112023");
    }

    public ArrayList<Socio> getSocios() {
        return socios;
    }

    public ArrayList<Pista> getPistas() {
        return pistas;
    }

    public ArrayList<Reserva> getReservas() {
        return reservas;
    }

    /**
     * Metodo que carga los datos de socios de la base de datos
     *
     * @author Hugo
     */

    public void cargarSocios() throws SQLException {
        String consulta = "select * from socios";
        PreparedStatement pst = conexion.prepareStatement(consulta);
        ResultSet rs = pst.executeQuery();

        while (rs.next()) {
            Socio s = new Socio(rs.getString(1), rs.getString(2), rs.getString(3),
                    rs.getString(4), rs.getString(5), rs.getString(6));
            socios.add(s);
        }

    }

    /**
     * Metodo que carga los datos de pistas de la base de datos
     *
     * @author Hugo
     */

    public void cargarPistas() throws SQLException {
        String consulta = "select * from pistas";
        PreparedStatement pst = conexion.prepareStatement(consulta);
        ResultSet rs = pst.executeQuery();

        while (rs.next()) {
            Pista p = new Pista(rs.getString(1), rs.getString(2), rs.getString(3),
                    rs.getBoolean(4));
            pistas.add(p);
        }
    }

    /**
     * Metodo que carga los datos de reservas de la base de datos
     *
     * @author Hugo
     */

    public void cargarReservas() throws SQLException {
        String consulta = "select * from reservas";
        PreparedStatement pst = conexion.prepareStatement(consulta);
        ResultSet rs = pst.executeQuery();

        while (rs.next()) {
            Reserva r = new Reserva(rs.getString(1), rs.getString(2), rs.getString(3),
                    rs.getObject(4, LocalDate.class), rs.getObject(5, LocalTime.class), rs.getInt(6), rs.getDouble(7));
            reservas.add(r);
        }
    }


    /**
     * Metodo para dar de alta una pista
     * @param pista
     * @throws IdObligatorioException si la pista ya existe
     * @author Milena
     */
    public boolean insertarPista(Pista pista) throws SQLException {
        for (Pista pista1 : pistas) {
            if (pista1.getIdPista().equals(pista.getIdPista())) {
                return false;
            }
        }
        String sentenciaSQL = "INSERT INTO pistas VALUES (?,?,?)";
        PreparedStatement pst = null;
        pst = conexion.prepareStatement(sentenciaSQL);
        pst.setString(1, pista.getIdPista());
        pst.setString(2, pista.getDeporte());
        pst.setBoolean(3, pista.isDisponible());
        pst.executeUpdate();
        pistas.add(pista);
        return true;
    }

    /**
     * Metodo valida que un ID de socio no exista en el ArrayList de socios
     *
     * @param socio
     * @return false si el ID de socio ya existe
     * @author Milena
     */
    public boolean insertarSocio(Socio socio) throws SQLException {
        for (Socio socio1 : socios) {
            if (socio1.getIdSocio().equals(socio.getIdSocio())) {
                return false;
            }
        }
        String sentenciaSQL = "INSERT INTO socios VALUES (?,?,?,?,?,?,?)";
        PreparedStatement pst = null;
        pst = conexion.prepareStatement(sentenciaSQL);
        pst.setString(1, socio.getIdSocio());
        pst.setString(2, socio.getDni());
        pst.setString(3, socio.getNombre());
        pst.setString(4, socio.getApellidos());
        pst.setString(5, socio.getTelefono());
        pst.setString(6, socio.getEmail());
        pst.executeUpdate();
        socios.add(socio);
        return true;
    }

    /**
     * Metodo que busca el socio a bajar por ID y lo guarda en una variable de tipo Socio
     * Una vez que lo encuentra busca reservas asociadas a ese ID de socio, si hay una reserva
     * salta una excepcion y si no hay reservas lo elimina
     *
     * @param idSocio
     * @throws IdObligatorioException
     * @author Milena
     */
    public void bajaSocio(String idSocio) {
        Socio socioABajar = null;
        for (Socio socio1 : socios) {
            if (socio1.getIdSocio().equals(idSocio)) {
                socioABajar = socio1;
                break;
            }
        }
        if (socioABajar != null) {
            LocalDate fechaHoy = LocalDate.now();
            for (Reserva reserva : reservas) {
                if (reserva.getIdSocio().equals(socioABajar.getIdSocio()) && reserva.getFecha().isAfter(fechaHoy)) {
                    throw new IdObligatorioException("El socio no se puede dar de baja porque tiene reservas futuras");
                }
            }
            socios.remove(socioABajar);
        }
    }


    /**
     * Metodo para dar de alta una reserva
     * Verifica que el socio exista, que la pista exista y esté disponible,
     * y que no haya otra reserva que solape en la misma pista y horario
     * @param reserva
     * @return true si la reserva se añade correctamente
     * @throws IdObligatorioException si el socio o pista no existen, o si hay conflicto de horario
     * @author Milena
     */
    public boolean insertarReserva(Reserva reserva) throws SQLException {
        boolean socioExiste = false;
        for (Socio socio : socios) {
            if (socio.getIdSocio().equals(reserva.getIdSocio())) {
                socioExiste = true;
                break;
            }
        }
        if (!socioExiste) {
            throw new IdObligatorioException("No existe un socio con ese ID");
        }

        Pista pistaEncontrada = null;
        for (Pista pista : pistas) {
            if (pista.getIdPista().equals(reserva.getIdPista())) {
                pistaEncontrada = pista;
                break;
            }
        }
        if (pistaEncontrada == null) {
            throw new IdObligatorioException("No existe una pista con ese ID");
        }
        if (!pistaEncontrada.isDisponible()) {
            throw new IdObligatorioException("La pista no está disponible");
        }

        for (Reserva r : reservas) {
            if (r.getIdPista().equals(reserva.getIdPista()) && r.getFecha().equals(reserva.getFecha())) {
                boolean solapa = reserva.getHoraInicio().equals(r.getHoraInicio());
                if (solapa) {
                    throw new IdObligatorioException("Ya existe una reserva en esa pista en ese horario");
                }
            }
        }
        String sentenciaSQL = "INSERT INTO reservas VALUES (?,?,?,?,?,?,?)";
        PreparedStatement pst = null;
        pst = conexion.prepareStatement(sentenciaSQL);
        pst.setString(1, reserva.getIdReserva());
        pst.setString(2, reserva.getIdSocio());
        pst.setString(3, reserva.getIdPista());
        pst.setObject(4, reserva.getFecha());
        pst.setObject(5, reserva.getHoraInicio());
        pst.setInt(6, reserva.getDuracionMin());
        pst.setDouble(7, reserva.getPrecio());
        pst.executeUpdate();
        reservas.add(reserva);
        return true;
    }

    /**
     * Metodo para dar de baja una reserva por ID
     * @param idReserva
     * @throws IdObligatorioException si la reserva no existe
     * @author Luis
     */
    public void bajaReserva(String idReserva) {
        Reserva reservaAEliminar = null;
        for (Reserva reserva : reservas) {
            if (reserva.getIdReserva().trim().equalsIgnoreCase(idReserva)) {
                reservaAEliminar = reserva;
                break;
            }
        }
        if (reservaAEliminar == null) {
            throw new IdObligatorioException("No existe una reserva con ese ID");
        }
        reservas.remove(reservaAEliminar);
    }



}
