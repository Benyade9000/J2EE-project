<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="fr.hotline.i1.*" %>
<%
    request.setCharacterEncoding("UTF-8");

    String email = request.getParameter("email");
    String sujet = request.getParameter("sujet");
    String description = request.getParameter("description");

    String error = Validation.email(email);
    if (error == null) error = Validation.required(sujet, "sujet");
    if (error == null) error = Validation.max(sujet, 255, "sujet");
    if (error == null) error = Validation.required(description, "description");
    if (error == null) error = Validation.max(description, 2000, "description");

    if (error != null) {
        request.setAttribute("error", error);
        request.getRequestDispatcher("index.jsp").forward(request, response);
        return;
    }

    email = email.trim();
    sujet = sujet.trim();
    description = description.trim();

    try {
        Client client = new ClientDao().findByEmail(email);
        if (client == null) {
            session.setAttribute("draftEmail", email);
            session.setAttribute("draftSujet", sujet);
            session.setAttribute("draftDescription", description);
            response.sendRedirect("register.jsp");
            return;
        }

        Ticket ticket = new TicketDao().create(client.getId(), sujet, description);
        response.sendRedirect("confirmation.jsp?id=" + ticket.getId());
    } catch (Exception e) {
        request.setAttribute("error", "Erreur base de donnees : " + e.getMessage());
        request.getRequestDispatcher("index.jsp").forward(request, response);
    }
%>
