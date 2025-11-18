package servicio;


import modelo.*;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

public class ClubDeportivo {

    //Conexion a la base de datos
    private Connection conexion;

    //TODO ELIMINAR ESTO
    ArrayList<Socio> socios = new ArrayList<>();
    ArrayList<Reserva> reservas = new ArrayList<>();
    ArrayList<Pista> pistas = new ArrayList<>();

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
     * @param s
     * @return false si el ID de socio ya existe
     * @author Milena
     */
    public boolean insertarSocio(Socio s) throws SQLException {
        String sentencia1 = "SELECT * FROM socios WHERE id_socio = ?";
        PreparedStatement pst1 = conexion.prepareStatement(sentencia1);
        ResultSet rs1 = pst1.executeQuery();
        while (rs1.next()) {
            if (rs1.getString(1).equals(s.getIdSocio())) {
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
        String sentencia1 = "SELECT * FROM socios WHERE id_socio = ?";
        PreparedStatement pst1 = conexion.prepareStatement(sentencia1);
        ResultSet rs1 = pst1.executeQuery();
        while (rs1.next()) {
            if (rs1.getString(1).equals(reserva.getIdSocio())) {
                socioExiste = true;
            }
        }

        if (!socioExiste) {
            throw new IdObligatorioException("No existe un socio con ese ID");
        }

        Pista pistaEncontrada = null;
        String sentencia2 = "SELECT * FROM pistas WHERE id_pista = ?";
        PreparedStatement pst2 = conexion.prepareStatement(sentencia2);
        ResultSet rs2 = pst2.executeQuery();
        while (rs2.next()) {
            if (rs2.getString(1).equals(reserva.getIdPista())) {
                pistaEncontrada = new Pista(rs2.getString(1), rs2.getString(2), rs2.getString(3), rs2.getBoolean(4));
            }
        }

        if (pistaEncontrada == null) {
            throw new IdObligatorioException("No existe una pista con ese ID");
        }
        if (!pistaEncontrada.isDisponible()) {
            throw new IdObligatorioException("La pista no está disponible");
        }

        String sentencia3 = "SELECT * FROM reservas WHERE id_socio = ? AND id_pista = ? AND fecha = ? AND hora_inicio = ?";
        PreparedStatement pst3 = conexion.prepareStatement(sentencia3);
        ResultSet rs3 = pst3.executeQuery();
        while (rs3.next()) {
            if (rs3.getString(1).equals(reserva.getIdSocio()) && rs3.getString(2).equals(reserva.getIdPista()) && rs3.getObject(3).equals(reserva.getFecha()) && rs3.getObject(4).equals(reserva.getHoraInicio())) {
                throw new IdObligatorioException("Ya existe una reserva en esa pista en ese horario");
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
        return true;
    }
    /**
     * Metodo para dar de alta una pista
     * @param p
     * @throws IdObligatorioException si la pista ya existe
     * @author Milena
     */
    public boolean insertarPista(Pista p) throws SQLException {
        String sentencia1 = "SELECT * FROM pistas WHERE id_pista = ?";
        PreparedStatement pst1 = conexion.prepareStatement(sentencia1);
        ResultSet rs1 = pst1.executeQuery();
        while (rs1.next()) {
            if (rs1.getString(1).equals(p.getIdPista())) {
                throw new IdObligatorioException("Ya existe una pista con ese ID");
            }
        }

        String sentenciaSQL = "INSERT INTO pistas VALUES (?,?,?)";
        PreparedStatement pst = null;
        pst = conexion.prepareStatement(sentenciaSQL);
        pst.setString(1, p.getIdPista());
        pst.setString(2, p.getDeporte());
        pst.setBoolean(3, p.isDisponible());
        pst.executeUpdate();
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
