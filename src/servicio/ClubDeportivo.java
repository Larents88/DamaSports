package servicio;


import modelo.*;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

public class ClubDeportivo {

    //Conexion a la base de datos
    private Connection conexion;

    //Estos arryaLists hay que borrarlos
    ArrayList<Socio> socios = new ArrayList<>();
    ArrayList<Pista> pistas = new ArrayList<>();
    ArrayList<Reserva> reservas = new ArrayList<>();

    public ClubDeportivo() throws SQLException {

        //Conexión para Hugo
        conexion = DriverManager.getConnection("jdbc:mysql://localhost:3307/club_dama", "root", "alumnoDAM");
    }

    /**
     * Metodo que carga los datos de socios de la base de datos
     *
     * @author Hugo
     */

    public ArrayList<Socio> cargarSocios() throws SQLException {

        ArrayList<Socio> socios = new ArrayList<>();
        String consulta = "select * from socios";
        PreparedStatement pst = conexion.prepareStatement(consulta);
        ResultSet rs = pst.executeQuery();

        while (rs.next()) {
            Socio s = new Socio(rs.getString(1), rs.getString(2), rs.getString(3),
                    rs.getString(4), rs.getString(5), rs.getString(6));
            socios.add(s);
        }

        return socios;
    }

    /**
     * Metodo que carga los datos de pistas de la base de datos
     *
     * @author Hugo
     */

    public ArrayList<Pista> cargarPistas() throws SQLException {

        ArrayList<Pista> pistas = new ArrayList<>();
        String consulta = "select * from pistas";
        PreparedStatement pst = conexion.prepareStatement(consulta);
        ResultSet rs = pst.executeQuery();

        while (rs.next()) {
            Pista p = new Pista(rs.getString(1), rs.getString(2), rs.getString(3),
                    rs.getBoolean(4));
            pistas.add(p);
        }
        return pistas;
    }

    /**
     * Metodo que carga los datos de reservas de la base de datos
     *
     * @author Hugo
     */

    public ArrayList<Reserva> cargarReservas() throws SQLException {
        ArrayList<Reserva> reservas = new ArrayList<>();
        String consulta = "select * from reservas";
        PreparedStatement pst = conexion.prepareStatement(consulta);
        ResultSet rs = pst.executeQuery();

        while (rs.next()) {
            Reserva r = new Reserva(rs.getString(1), rs.getString(2), rs.getString(3),
                    rs.getObject(4, LocalDate.class), rs.getObject(5, LocalTime.class), rs.getInt(6), rs.getInt(7));
            reservas.add(r);
        }
        return reservas;
    }


    /**
     * Metodo que carga los id de pistas de la base de datos en el Combobox
     *
     * @author Hugo
     */
    public ArrayList<String> cargarPistasCombobox() throws SQLException {
        ArrayList<String> id = new ArrayList<>();
        String consulta = "SELECT id_pista FROM pistas";
        PreparedStatement pst = conexion.prepareStatement(consulta);
        ResultSet rs = pst.executeQuery();

        while (rs.next()) {
            id.add(rs.getString("id_pista"));
        }
        return id;
    }

    // ---MÉTODOS DE SOCIO---

    /**
     * Metodo valida que un ID de socio no exista en el ArrayList de socios
     *
     * @param socio
     * @return false si el ID de socio ya existe
     * @author Milena
     */
    public boolean insertarSocio(Socio s) throws SQLException {
        for (Socio socio : socios) {
            if (s.getIdSocio().equals(socio.getIdSocio())) {
                return false;
            }
        }
        String sentenciaSQL = "INSERT INTO socios VALUES (?,?,?,?,?,?,?)";
        PreparedStatement pst = null;
        pst = conexion.prepareStatement(sentenciaSQL);
        pst.setString(1, s.getIdSocio());
        pst.setString(2, s.getDni());
        pst.setString(3, s.getNombre());
        pst.setString(4, s.getApellidos());
        pst.setString(5, s.getTelefono());
        pst.setString(6, s.getEmail());
        pst.executeUpdate();
        socios.add(s);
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
     * Metodo para dar de alta una pista
     * @param pista
     * @throws IdObligatorioException si la pista ya existe
     * @author Milena
     */
    public boolean insertarPista(Pista p) throws SQLException {
        for (Pista pista : pistas) {
            if (p.getIdPista().equals(pista.getIdPista())) {
                return false;
            }
        }
        String sentenciaSQL = "INSERT INTO pistas VALUES (?,?,?)";
        PreparedStatement pst = null;
        pst = conexion.prepareStatement(sentenciaSQL);
        pst.setString(1, p.getIdPista());
        pst.setString(2, p.getDeporte());
        pst.setBoolean(3, p.isDisponible());
        pst.executeUpdate();
        pistas.add(p);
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



    public void cambiarDisponibilidadPista(String idPista, Boolean seleccionado) throws SQLException {

        if (seleccionado) {

            String update = "UPDATE pistas SET disponible = ? WHERE id_pista = ?";
            PreparedStatement pst2 = conexion.prepareStatement(update);
            pst2.setInt(1,1);
            pst2.setString(2,idPista);
            pst2.executeUpdate();

        }

        if (!seleccionado) {
            String update = "UPDATE pistas SET disponible = ? WHERE id_pista = ?";
            PreparedStatement pst2 = conexion.prepareStatement(update);
            pst2.setInt (1,0);
            pst2.setString(2,idPista);
            pst2.executeUpdate();
        }

    }

}
