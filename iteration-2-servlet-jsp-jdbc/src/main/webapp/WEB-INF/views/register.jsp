<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="fr.hotline.i2.Draft, fr.hotline.i2.Html" %>
<%
    Draft draft = (Draft) request.getAttribute("draft");
    String error = (String) request.getAttribute("error");
    String prenom = (String) request.getAttribute("prenom");
    String nom = (String) request.getAttribute("nom");
    String telephone = (String) request.getAttribute("telephone");
%>
<jsp:include page="includes/header.jsp"/>
<section class="card">
    <h1>Creer votre compte client</h1>
    <p class="muted">L'adresse <strong><%= Html.escape(draft.getEmail()) %></strong> n'est pas encore connue.
        Completez vos informations : la demande sera enregistree dans la foulee.</p>

    <div class="summary">
        <p><span class="label">Sujet</span> <%= Html.escape(draft.getSujet()) %></p>
        <p><span class="label">Description</span> <%= Html.escape(draft.getDescription()) %></p>
    </div>

    <% if (error != null) { %>
    <div class="alert" role="alert"><%= Html.escape(error) %></div>
    <% } %>

    <form action="<%= request.getContextPath() %>/support" method="post" class="form">
        <input type="hidden" name="action" value="registerSubmit">

        <label for="prenom">Prenom</label>
        <input id="prenom" name="prenom" type="text" maxlength="100" required
               value="<%= Html.escape(prenom) %>">

        <label for="nom">Nom</label>
        <input id="nom" name="nom" type="text" maxlength="100" required
               value="<%= Html.escape(nom) %>">

        <label for="telephone">Telephone</label>
        <input id="telephone" name="telephone" type="tel" maxlength="30" required
               value="<%= Html.escape(telephone) %>">

        <button type="submit" class="btn">S'inscrire et envoyer la demande</button>
    </form>
</section>
<jsp:include page="includes/footer.jsp"/>
