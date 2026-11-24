<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="fr.hotline.i1.*, java.util.List" %>
<%
    List<Ticket> tickets = null;
    String error = null;
    try {
        tickets = new TicketDao().findAll();
    } catch (Exception e) {
        error = "Erreur base de donnees : " + e.getMessage();
    }
%>
<jsp:include page="includes/header.jsp"/>
<section class="card">
    <h1>Demandes de support</h1>
    <% if (error != null) { %>
    <div class="alert" role="alert"><%= Html.escape(error) %></div>
    <% } else if (tickets == null || tickets.isEmpty()) { %>
    <p class="muted">Aucune demande pour le moment.
        <a href="index.jsp">Creer la premiere</a>.</p>
    <% } else { %>
    <table class="table">
        <thead>
        <tr>
            <th>#</th>
            <th>Client</th>
            <th>Sujet</th>
            <th>Statut</th>
            <th>Date</th>
            <th></th>
        </tr>
        </thead>
        <tbody>
        <% for (Ticket t : tickets) { %>
        <tr>
            <td><%= t.getId() %></td>
            <td><%= Html.escape(t.getClientComplet()) %><br>
                <small><%= Html.escape(t.getClientEmail()) %></small></td>
            <td><%= Html.escape(t.getSujet()) %></td>
            <td><span class="pill"><%= Html.escape(t.getStatut()) %></span></td>
            <td><%= Html.escape(t.getDateCreationAffichee()) %></td>
            <td><a href="confirmation.jsp?id=<%= t.getId() %>">Detail</a></td>
        </tr>
        <% } %>
        </tbody>
    </table>
    <% } %>
</section>
<jsp:include page="includes/footer.jsp"/>
