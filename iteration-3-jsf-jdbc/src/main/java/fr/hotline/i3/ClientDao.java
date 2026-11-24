package fr.hotline.i3;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class ClientDao {

    public Client findByEmail(String email) throws SQLException {
        try (Connection cn = Db.getConnection()) {
            return findByEmail(cn, email);
        }
    }

    public Client findByEmail(Connection cn, String email) throws SQLException {
        String sql = "SELECT id, email, nom, prenom, telephone FROM clients WHERE email = ?";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public Client create(Client client) throws SQLException {
        try (Connection cn = Db.getConnection()) {
            return create(cn, client);
        }
    }

    public Client create(Connection cn, Client client) throws SQLException {
        String sql = "INSERT INTO clients (email, nom, prenom, telephone) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, client.getEmail());
            ps.setString(2, client.getNom());
            ps.setString(3, client.getPrenom());
            ps.setString(4, client.getTelephone());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    client.setId(keys.getLong(1));
                }
            }
            return client;
        }
    }

    private Client map(ResultSet rs) throws SQLException {
        Client client = new Client();
        client.setId(rs.getLong("id"));
        client.setEmail(rs.getString("email"));
        client.setNom(rs.getString("nom"));
        client.setPrenom(rs.getString("prenom"));
        client.setTelephone(rs.getString("telephone"));
        return client;
    }
}
