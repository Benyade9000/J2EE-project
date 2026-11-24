<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="fr.hotline.i1.*" %>
<%
    request.setCharacterEncoding("UTF-8");

    String email = (String) session.getAttribute("draftEmail");
    if (email == null) {
        response.sendRedirect("index.jsp");
        return;
    }
    String sujet = (String) session.getAttribute("draftSujet");
    String description = (String) session.getAttribute("draftDescription");

    String prenom = request.getParameter("prenom");
    String nom = request.getParameter("nom");
    String telephone = request.getParameter("telephone");

    String error = Validation.name(prenom, "prenom");
    if (error == null) error = Validation.name(nom, "nom");
    if (error == null) error = Validation.phone(telephone);

    if (error != null) {
        request.setAttribute("error", error);
        request.getRequestDispatcher("register.jsp").forward(request, response);
        return;
    }

    try {
        ClientDao clientDao = new ClientDao();
        Client client = clientDao.findByEmail(email);
        if (client == null) {
            client = new Client();
            client.setEmail(email);
            client.setPrenom(prenom.trim());
            client.setNom(nom.trim());
            client.setTelephone(telephone.trim());
            client = clientDao.create(client);
        }

        Ticket ticket = new TicketDao().create(client.getId(), sujet, description);
        session.removeAttribute("draftEmail");
        session.removeAttribute("draftSujet");
        session.removeAttribute("draftDescription");
        response.sendRedirect("confirmation.jsp?id=" + ticket.getId());
    } catch (Exception e) {
        request.setAttribute("error", "Erreur base de donnees : " + e.getMessage());
        request.getRequestDispatcher("register.jsp").forward(request, response);
    }
%>
