package servicio;


import modelo.*;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

public class ClubDeportivo {

    //Conexion a la base de datos
    private Connection conexion;


    public ClubDeportivo() throws SQLException {

        //Conexión para Hugo
        conexion = DriverManager.getConnection("jdbc:mysql://localhost:3307/club_dama", "root", "alumnoDAM");
        //Conexion para Daniel
        //conexion = DriverManager.getConnection("jdbc:mysql://localhost:3307/club_dama", "root", "1234");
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


    // ---MÉTODOS DE SOCIO---

    /**
     * Metodo valida que un ID de socio no exista en el ArrayList de socios
     *
     * @return false si el ID de socio ya existe
     * @author Milena
     */
    public boolean insertarSocio(Socio s) throws SQLException {

        boolean altaValido = true;

        String comprobacionId = "SELECT * FROM socios where id_socio = ?";
        PreparedStatement pst1 = conexion.prepareStatement(comprobacionId);
        pst1.setString(1, s.getIdSocio());
        ResultSet rs = pst1.executeQuery();

        if (rs.next()) {
            //Si al menos me devuelve una fila, significa que ya existe un socio asigando a ese ID, por tanto, el registro no es válido
            altaValido = false;
            return altaValido;
        }


        String sentenciaSQL = "INSERT INTO socios VALUES (?,?,?,?,?,?)";
        PreparedStatement pst = null;
        pst = conexion.prepareStatement(sentenciaSQL);
        pst.setString(1, s.getIdSocio());
        pst.setString(2, s.getDni());
        pst.setString(3, s.getNombre());
        pst.setString(4, s.getApellidos());
        pst.setString(5, s.getTelefono());
        pst.setString(6, s.getEmail());
        pst.executeUpdate();

        return altaValido;
    }


    // --- MÉTODOS DE RESERVA ---


    /**
     * Metodo para dar de alta una reserva
     * Verifica que el socio exista, que la pista exista y esté disponible,
     * y que no haya otra reserva que solape en la misma pista y horario
     *
     * @param reserva
     * @return true si la reserva se añade correctamente
     * @throws IdObligatorioException si el socio o pista no existen, o si hay conflicto de horario
     * @author Milena
     */
    public String insertarReserva(Reserva reserva) throws SQLException {

        //Comprobación para ver si el id de la reserva ya existe
        String comprobacionId = "SELECT * FROM reservas where id_reserva = ?";
        PreparedStatement pst1 = conexion.prepareStatement(comprobacionId);
        pst1.setString(1, reserva.getIdReserva());
        ResultSet rs1 = pst1.executeQuery();

        if (rs1.next()) {
            //Si al menos me devuelve una fila, significa que ya existe una reserva asignada a ese ID, por tanto, el registro no es válido
            return "Id Existente";
        }

        //Comprobación pora ver si la fecha de la reserva introducida es anterior a la actual
        if (reserva.getFecha().isBefore(LocalDate.now())) {
            return "Fecha anterior";
        }

        //Comprobación para ver si la pista que se va a añadir a la reserva está disponible
        String consultaDisponibilidadPista = "SELECT disponible FROM pistas where id_pista = ?";
        PreparedStatement pst2 = conexion.prepareStatement(consultaDisponibilidadPista);
        pst2.setString(1, reserva.getIdPista());
        ResultSet rs2 = pst2.executeQuery();

        String disponibilidad = "";
        if (rs2.next()) {
            disponibilidad = rs2.getString("disponible");
        }

        if (disponibilidad.equals("0")) {
            return "Pista no disponible";
        }

        //Comprobación para ver si la misma pista reservada dos veces,
        //se encuentra asignada a otra hora o día para que no haya incoherencia con las fechas

        String comprobacionPistaYaReservada = "SELECT fecha FROM reservas where id_pista = ?";
        PreparedStatement pst3 = conexion.prepareStatement(comprobacionPistaYaReservada);
        pst3.setString(1, reserva.getIdPista());
        ResultSet rs3 = pst3.executeQuery();

        while (rs3.next()) {

            LocalDate fecha =  rs3.getObject("fecha", LocalDate.class);

            if (!reserva.getFecha().isAfter(fecha)) {
                return "Fecha de pista no válida";
            }

        }


            String sentenciaSQL = "INSERT INTO reservas VALUES (?,?,?,?,?,?,?)";
            PreparedStatement pst4 = conexion.prepareStatement(sentenciaSQL);
            pst4.setString(1, reserva.getIdReserva());
            pst4.setString(2, reserva.getIdSocio());
            pst4.setString(3, reserva.getIdPista());
            pst4.setObject(4, reserva.getFecha());
            pst4.setObject(5, reserva.getHoraInicio());
            pst4.setInt(6, reserva.getDuracionMin());
            pst4.setDouble(7, reserva.getPrecio());
            pst4.executeUpdate();

            return "Reserva validada";
    }

        /**
         * Metodo para dar de alta una pista
         *
         * @throws IdObligatorioException si la pista ya existe
         * @author Milena
         */
        public boolean insertarPista (Pista p) throws SQLException {

            boolean altaValido = true;

            String comprobacionId = "SELECT * FROM pistas where id_pista = ?";
            PreparedStatement pst1 = conexion.prepareStatement(comprobacionId);
            pst1.setString(1, p.getIdPista());
            ResultSet rs = pst1.executeQuery();

            if (rs.next()) {
                //Si al menos me devuelve una fila, significa que ya existe una pista asigando a ese ID, por tanto, el registro no es válido
                altaValido = false;
                return altaValido;
            }

                String sentenciaSQL = "INSERT INTO pistas VALUES (?,?,?,?)";
                PreparedStatement pst2 = null;
                pst2 = conexion.prepareStatement(sentenciaSQL);
                pst2.setString(1, p.getIdPista());
                pst2.setString(2, p.getDeporte());
                pst2.setString(3, p.getDescripcion());
                pst2.setBoolean(4, p.isDisponible());
                pst2.executeUpdate();

                return altaValido;
        }

        /**
         * Metodo que elimina una reserva de la base de datos y de la lista de reservas
         *
         * @param idReserva
         * @author Daniel
         */


        /**
         * Metodo que elimina un socio de la base de datos y de la lista de socio
         *
         * @param idSocio
         * @author Daniel
         */
        public String bajaSocio (String idSocio) throws SQLException {

                    //Comprobación para ver si se ha elegido un socio para eliminarr
                    if (idSocio == null) return "Socio no seleccionado";

                    //Comprobación para ver si el socio tiene reservas activas
                    String consultaComprobacionSocioReserva = "SELECT id_reserva FROM reservas WHERE id_socio = ?";
                    PreparedStatement pst =  conexion.prepareStatement(consultaComprobacionSocioReserva);
                    pst.setString(1, idSocio);
                    ResultSet rs = pst.executeQuery();

                    if (rs.next()) {
                        return "Socio con reservas activas";
                    }

                    String delete = "DELETE FROM socios WHERE id_socio = ?";
                    PreparedStatement sentencia = null;

                    sentencia = conexion.prepareStatement(delete);
                    //Eliminará el socio con el ID que se haya seleccionado de la base de datos
                    sentencia.setString(1, idSocio);
                    sentencia.executeUpdate();

                    return "Baja validada";
            }

        public boolean cancelarReserva (String idReserva) throws SQLException {

            if (idReserva == null) return false;

            String delete = "DELETE FROM reservas WHERE id_reserva = ?";
            PreparedStatement sentencia = null;


            sentencia = conexion.prepareStatement(delete);
            //Eliminará el socio con el ID que se haya seleccionado de la base de datos
            sentencia.setString(1, idReserva);
            sentencia.executeUpdate();

            return true;
        }

        public ArrayList<String> cargarReservasCombobox () throws SQLException {

            ArrayList<String> reservas = new ArrayList<>();
            String consulta = "select id_reserva from reservas";
            PreparedStatement pst = conexion.prepareStatement(consulta);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                reservas.add(rs.getString(1));
            }
            return reservas;
        }

        public ArrayList<String> cargarSociosCombobox () throws SQLException {

            ArrayList<String> socios = new ArrayList<>();
            String consulta = "select id_socio from socios";
            PreparedStatement pst = conexion.prepareStatement(consulta);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                socios.add(rs.getString(1));
            }
            return socios;
        }

        /**
         * Metodo que carga los id de pistas de la base de datos en el Combobox
         *
         * @author Hugo
         */
        public ArrayList<String> cargarPistasCombobox () throws SQLException {
            ArrayList<String> id = new ArrayList<>();
            String consulta = "SELECT id_pista FROM pistas";
            PreparedStatement pst = conexion.prepareStatement(consulta);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                id.add(rs.getString("id_pista"));
            }
            return id;
        }

        /**
         * Metodo que cambia la disponibilidad de una pista en la base de datos
         * @param idPista
         * @param seleccionado
         * @throws SQLException
         * @author Hugo
         */

        public boolean cambiarDisponibilidadPista (String idPista, Boolean seleccionado) throws SQLException {

            if (idPista == null) return false;

            if (seleccionado) {

                String update = "UPDATE pistas SET disponible = ? WHERE id_pista = ?";
                PreparedStatement pst2 = conexion.prepareStatement(update);
                pst2.setInt(1, 1);
                pst2.setString(2, idPista);
                pst2.executeUpdate();

            }

            if (!seleccionado) {
                String update = "UPDATE pistas SET disponible = ? WHERE id_pista = ?";
                PreparedStatement pst2 = conexion.prepareStatement(update);
                pst2.setInt(1, 0);
                pst2.setString(2, idPista);
                pst2.executeUpdate();
            }

            return true;
        }

    }
