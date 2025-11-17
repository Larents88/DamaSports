package servicio;


import modelo.*;

import java.io.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

public class ClubDeportivo {

    //Conexion a la base de datos
    private Connection conexion;
    ArrayList<Socio> socios = new ArrayList<>();
    ArrayList<Pista> pistas = new ArrayList<>();
    ArrayList<Reserva> reservas = new ArrayList<>();

    public ClubDeportivo() throws SQLException {
        conexion = DriverManager.getConnection("jdbc:mysql://localhost:3307/club_dama", "root", "alumnoDAM");
    }

    /**
     * Metodo que cargalos datos de socios de la base de datos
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
     * Metodo que cargalos datos de pistas de la base de datos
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
     * Metodo que cargalos datos de reservas de la base de datos
     *
     * @author Hugo
     */

    public void cargarReservas() throws SQLException {
        String consulta = "select * from reservas";
        PreparedStatement pst = conexion.prepareStatement(consulta);
        ResultSet rs = pst.executeQuery();

        while (rs.next()) {
            Reserva r = new Reserva(rs.getString(1), rs.getString(2), rs.getString(3),
                    rs.getObject(4, LocalDate.class), rs.getObject(5, LocalTime.class), rs.getInt(6), rs.getInt(7));
            reservas.add(r);
        }
    }


    // ---MÉTODOS DE SOCIO---

    /**
     * Metodo valida que un ID de socio no exista en el ArrayList de socios
     *
     * @param socio
     * @return false si el ID de socio ya existe
     * @author Milena
     */
    public boolean altaSocio(Socio socio) {
        for (Socio socio1 : socios) {
            if (socio1.getIdSocio().equals(socio.getIdSocio())) {
                return false;
            }
        }
        socios.add(socio);
        return true;
    }

    /**
     * Metodo que elimina un socio de la base de datos y de la lista de socio
     *
     * @param idSocio
     * @author Daniel
     */
    public void bajaSocio(String idSocio) {
        String delete = "DELETE * FROM socios WHERE id_socio = idSocio";
        PreparedStatement sentencia = null;

        //una vez que elimines de la base de datos el socio, elimino de la lista de socio
        for (Reserva reserva : reservas) {
            if (reserva.getIdSocio().equals(idSocio)) {
                socios.remove(reserva);
            }
        }

        try {
            sentencia = conexion.prepareStatement(delete);
            sentencia.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (sentencia != null)
                try {
                    sentencia.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
        }


    }

    // --- MÉTODOS DE RESERVA ---

    public boolean altaReserva(Reserva reserva) {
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
                boolean solapa = !(reserva.getHoraInicio().isAfter(r.getHoraFin()) || reserva.getHoraFin().isBefore(r.getHoraInicio()));
                if (solapa) {
                    throw new IdObligatorioException("Ya existe una reserva en esa pista en ese horario");
                }
            }
        }

        reservas.add(reserva);

        return true;
    }

    /**
     * Metodo que elimina una reserva de la base de datos y de la lista de reservas
     *
     * @param idReserva
     * @author Daniel
     */

    public void bajaReserva(String idReserva) {
        String delete = "DELETE * FROM socios WHERE id_reserva = idReserva";
        PreparedStatement sentencia = null;

        //una vez que elimines de la base de datos la reserva, elimino de la lista de reservas
        for (Reserva reserva : reservas) {
            if (reserva.getIdSocio().equals(idReserva)) {
                socios.remove(reserva);
            }
        }

        try {
            sentencia = conexion.prepareStatement(delete);
            sentencia.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (sentencia != null)
                try {
                    sentencia.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
        }

    }

}
