<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="fr.hotline.i1.*" %>
<%
    Ticket ticket = null;
    String error = null;
    String idValue = request.getParameter("id");
    try {
        if (idValue != null && !idValue.isBlank()) {
            ticket = new TicketDao().findById(Long.parseLong(idValue.trim()));
            if (ticket == null) error = "Demande introuvable.";
        } else {
            error = "Identifiant de demande manquant.";
        }
    } catch (NumberFormatException e) {
        error = "Identifiant de demande invalide.";
    } catch (Exception e) {
        error = "Erreur base de donnees : " + e.getMessage();
    }
%>
<jsp:include page="includes/header.jsp"/>
<% if (ticket != null) { %>
<section class="card success">
    <h1>Demande enregistree</h1>
    <p class="badge">Ticket #<%= ticket.getId() %> &mdash; <%= Html.escape(ticket.getStatut()) %></p>
    <p>Merci <strong><%= Html.escape(ticket.getClientComplet()) %></strong>,
        votre demande a bien ete transmise au support technique.</p>

    <dl class="details">
        <dt>E-mail</dt><dd><%= Html.escape(ticket.getClientEmail()) %></dd>
        <dt>Sujet</dt><dd><%= Html.escape(ticket.getSujet()) %></dd>
        <dt>Description</dt><dd><%= Html.escape(ticket.getDescription()) %></dd>
        <dt>Date</dt><dd><%= Html.escape(ticket.getDateCreationAffichee()) %></dd>
    </dl>
    <p><a class="btn" href="index.jsp">Nouvelle demande</a>
        <a class="btn secondary" href="list.jsp">Voir toutes les demandes</a></p>
</section>
<% } else { %>
<section class="card">
    <h1>Demande introuvable</h1>
    <div class="alert" role="alert"><%= Html.escape(error) %></div>
    <p><a class="btn" href="index.jsp">Retour au formulaire</a></p>
</section>
<% } %>
<jsp:include page="includes/footer.jsp"/>
