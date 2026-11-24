<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="fr.hotline.i2.Html" %>
<%
    String error = (String) request.getAttribute("error");
%>
<jsp:include page="includes/header.jsp"/>
<section class="card">
    <h1>Demande introuvable</h1>
    <div class="alert" role="alert"><%= Html.escape(error) %></div>
    <p><a class="btn" href="<%= request.getContextPath() %>/support?action=new">Retour au formulaire</a>
        <a class="btn secondary" href="<%= request.getContextPath() %>/support?action=list">Voir les demandes</a></p>
</section>
<jsp:include page="includes/footer.jsp"/>
