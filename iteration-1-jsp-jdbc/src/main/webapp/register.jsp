<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="fr.hotline.i1.Html" %>
<%
    request.setCharacterEncoding("UTF-8");
    String email = (String) session.getAttribute("draftEmail");
    if (email == null) {
        response.sendRedirect("index.jsp");
        return;
    }
    String sujet = (String) session.getAttribute("draftSujet");
    String description = (String) session.getAttribute("draftDescription");
    String error = (String) request.getAttribute("error");
%>
<jsp:include page="includes/header.jsp"/>
<section class="card">
    <h1>Creer votre compte client</h1>
    <p class="muted">L'adresse <strong><%= Html.escape(email) %></strong> n'est pas encore connue.
        Completez vos informations : la demande sera enregistree dans la foulee.</p>

    <div class="summary">
        <p><span class="label">Sujet</span> <%= Html.escape(sujet) %></p>
        <p><span class="label">Description</span> <%= Html.escape(description) %></p>
    </div>

    <% if (error != null) { %>
    <div class="alert" role="alert"><%= Html.escape(error) %></div>
    <% } %>

    <form action="register-submit.jsp" method="post" class="form">
        <label for="prenom">Prenom</label>
        <input id="prenom" name="prenom" type="text" maxlength="100" required
               value="<%= Html.escape(request.getParameter("prenom")) %>">

        <label for="nom">Nom</label>
        <input id="nom" name="nom" type="text" maxlength="100" required
               value="<%= Html.escape(request.getParameter("nom")) %>">

        <label for="telephone">Telephone</label>
        <input id="telephone" name="telephone" type="tel" maxlength="30" required
               value="<%= Html.escape(request.getParameter("telephone")) %>">

        <button type="submit" class="btn">S'inscrire et envoyer la demande</button>
    </form>
</section>
<jsp:include page="includes/footer.jsp"/>
