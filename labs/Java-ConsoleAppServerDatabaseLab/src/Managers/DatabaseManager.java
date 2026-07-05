package Managers;

import LabWorks.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.security.MessageDigest;

public class DatabaseManager {

    private Connection conn;

    public DatabaseManager(String user, String password) throws Exception {
        conn = DriverManager.getConnection(
                "jdbc:postgresql://pg:5432/studs",
                user,
                password
        );
    }


    private String hash(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD2");
            byte[] bytes = md.digest(password.getBytes());

            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }

            return sb.toString();

        } catch (Exception e) {
            throw new RuntimeException("Ошибка хеширования", e);
        }
    }

    public boolean login(String login, String password) {
        if (login == null || password == null) {
            return false;
        }

        try {
            String sql = "SELECT 1 FROM users WHERE login=? AND password=?";
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, login);
            ps.setString(2, hash(password));

            ResultSet rs = ps.executeQuery();
            return rs.next();

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    public boolean register(String login, String password) {
        if (login == null || login.isBlank() || password == null || password.isBlank()) {
            return false;
        }

        try {
            String sql = "INSERT INTO users(login, password) VALUES (?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, login);
            ps.setString(2, hash(password));

            ps.executeUpdate();
            return true;

        } catch (SQLException e) {

            if ("23505".equals(e.getSQLState())) {
                return false;
            }

            throw new RuntimeException("Ошибка БД", e);
        }
    }
    public boolean insert(LabWork lw, String user) {
        try {
            String sql = "INSERT INTO labworks(name, x, y, owner) VALUES (?, ?, ?, ?) RETURNING id";
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, lw.getName());
            if (lw.getCoordinates() != null) {
                ps.setDouble(2, lw.getCoordinates().getX());
                ps.setDouble(3, lw.getCoordinates().getY());
            } else {
                ps.setNull(2, Types.DOUBLE);
                ps.setNull(3, Types.DOUBLE);
            }
            ps.setString(4, user);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                lw.setId(rs.getLong("id"));
            }

            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }


    public boolean delete(Long id, String user) {
        try {
            String sql = "DELETE FROM labworks WHERE id=? AND owner=?";
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setLong(1, id);
            ps.setString(2, user);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }


    public boolean update(Long id, LabWork lw, String user) {
        try {
            String sql = "UPDATE labworks SET name=?, x=?, y=? WHERE id=? AND owner=?";
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, lw.getName());
            ps.setDouble(2, lw.getCoordinates().getX());
            ps.setDouble(3, lw.getCoordinates().getY());
            ps.setLong(4, id);
            ps.setString(5, user);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean clear(String user) {
        try {
            String sql = "DELETE FROM labworks WHERE owner=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, user);

            ps.executeUpdate();
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<LabWork> loadAll() {
        List<LabWork> list = new ArrayList<>();

        try {
            String sql = "SELECT * FROM labworks";
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql);

            while (rs.next()) {
                double x = rs.getDouble("x");
                double y = rs.getDouble("y");

                Coordinates coords = new Coordinates((long) Math.round(x), (float) y);
                LabWork lw = new LabWork(
                        rs.getLong("id"),
                        rs.getString("name"),
                        coords,
                        null,
                        null,
                        null,
                        null
                );

                lw.setOwner(rs.getString("owner"));
                list.add(lw);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }
}
