<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="fr.hotline.i2.Html, fr.hotline.i2.Ticket" %>
<%
    Ticket ticket = (Ticket) request.getAttribute("ticket");
%>
<jsp:include page="includes/header.jsp"/>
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
    <p><a class="btn" href="<%= request.getContextPath() %>/support?action=new">Nouvelle demande</a>
        <a class="btn secondary" href="<%= request.getContextPath() %>/support?action=list">Voir toutes les demandes</a></p>
</section>
<jsp:include page="includes/footer.jsp"/>
