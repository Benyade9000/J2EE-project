package fr.hotline.i3;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class TicketDao {

    public Ticket create(long clientId, String sujet, String description) throws SQLException {
        try (Connection cn = Db.getConnection()) {
            return create(cn, clientId, sujet, description);
        }
    }

    public Ticket create(Connection cn, long clientId, String sujet, String description) throws SQLException {
        String sql = "INSERT INTO tickets (client_id, sujet, description, statut) VALUES (?, ?, ?, 'OUVERT')";
        long id;
        try (PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, clientId);
            ps.setString(2, sujet);
            ps.setString(3, description);
            ps.executeUpdate();
            id = 0;
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    id = keys.getLong(1);
                }
            }
        }
        return findById(cn, id);
    }

    public Ticket findById(long id) throws SQLException {
        try (Connection cn = Db.getConnection()) {
            return findById(cn, id);
        }
    }

    public Ticket findById(Connection cn, long id) throws SQLException {
        String sql = "SELECT t.id, t.client_id, t.sujet, t.description, t.statut, t.date_creation, "
                + "c.email, c.nom, c.prenom "
                + "FROM tickets t JOIN clients c ON c.id = t.client_id WHERE t.id = ?";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public List<Ticket> findAll() throws SQLException {
        String sql = "SELECT t.id, t.client_id, t.sujet, t.description, t.statut, t.date_creation, "
                + "c.email, c.nom, c.prenom "
                + "FROM tickets t JOIN clients c ON c.id = t.client_id ORDER BY t.date_creation DESC, t.id DESC";
        List<Ticket> tickets = new ArrayList<>();
        try (Connection cn = Db.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                tickets.add(map(rs));
            }
        }
        return tickets;
    }

    private Ticket map(ResultSet rs) throws SQLException {
        Ticket ticket = new Ticket();
        ticket.setId(rs.getLong("id"));
        ticket.setClientId(rs.getLong("client_id"));
        ticket.setSujet(rs.getString("sujet"));
        ticket.setDescription(rs.getString("description"));
        ticket.setStatut(rs.getString("statut"));
        Timestamp created = rs.getTimestamp("date_creation");
        if (created != null) {
            ticket.setDateCreation(created.toLocalDateTime());
        }
        ticket.setClientEmail(rs.getString("email"));
        ticket.setClientNom(rs.getString("nom"));
        ticket.setClientPrenom(rs.getString("prenom"));
        return ticket;
    }
}
