<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="fr.hotline.i2.Html, fr.hotline.i2.Ticket, java.util.List" %>
<%
    List<Ticket> tickets = (List<Ticket>) request.getAttribute("tickets");
%>
<jsp:include page="includes/header.jsp"/>
<section class="card">
    <h1>Demandes de support</h1>
    <% if (tickets == null || tickets.isEmpty()) { %>
    <p class="muted">Aucune demande pour le moment.
        <a href="<%= request.getContextPath() %>/support?action=new">Creer la premiere</a>.</p>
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
            <td><a href="<%= request.getContextPath() %>/support?action=detail&amp;id=<%= t.getId() %>">Detail</a></td>
        </tr>
        <% } %>
        </tbody>
    </table>
    <% } %>
</section>
<jsp:include page="includes/footer.jsp"/>
