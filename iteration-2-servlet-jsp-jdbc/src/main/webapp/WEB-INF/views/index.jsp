<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="fr.hotline.i2.Html" %>
<%
    String error = (String) request.getAttribute("error");
    String email = (String) request.getAttribute("email");
    String sujet = (String) request.getAttribute("sujet");
    String description = (String) request.getAttribute("description");
%>
<jsp:include page="includes/header.jsp"/>
<section class="card">
    <h1>Signaler un probleme technique</h1>
    <p class="muted">Renseignez votre adresse e-mail et decrivez votre probleme.
        Si vous n'etes pas encore enregistre, un formulaire d'inscription s'affichera.</p>

    <% if (error != null) { %>
    <div class="alert" role="alert"><%= Html.escape(error) %></div>
    <% } %>

    <form action="<%= request.getContextPath() %>/support" method="post" class="form">
        <input type="hidden" name="action" value="submit">

        <label for="email">Adresse e-mail</label>
        <input id="email" name="email" type="email" maxlength="255" required
               value="<%= Html.escape(email) %>" placeholder="prenom.nom@exemple.fr">

        <label for="sujet">Sujet</label>
        <input id="sujet" name="sujet" type="text" maxlength="255" required
               value="<%= Html.escape(sujet) %>" placeholder="Ex. : connexion impossible">

        <label for="description">Description detaillee</label>
        <textarea id="description" name="description" rows="6" maxlength="2000" required
                  placeholder="Decrivez le probleme, les etapes et le message d'erreur..."><%= Html.escape(description) %></textarea>

        <button type="submit" class="btn">Envoyer la demande</button>
    </form>
</section>
<jsp:include page="includes/footer.jsp"/>
