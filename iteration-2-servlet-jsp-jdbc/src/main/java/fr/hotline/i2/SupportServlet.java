package fr.hotline.i2;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Controleur unique (MVC 2) : toutes les requetes passent par /support.
 * La servlet valide, appelle la couche metier puis choisit la vue JSP.
 */
public class SupportServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final SupportService service = new SupportService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        handle(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        handle(req, resp);
    }

    private void handle(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");
        if (action == null || action.isBlank()) {
            action = "new";
        }

        try {
            switch (action) {
                case "new" -> showForm(req, resp, null);
                case "submit" -> submit(req, resp);
                case "register" -> showRegister(req, resp, null);
                case "registerSubmit" -> registerSubmit(req, resp);
                case "list" -> showList(req, resp);
                case "detail" -> showDetail(req, resp);
                default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Action inconnue : " + action);
            }
        } catch (SQLException e) {
            req.setAttribute("error", "Erreur base de donnees : " + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/index.jsp").forward(req, resp);
        }
    }

    private void showForm(HttpServletRequest req, HttpServletResponse resp, String error)
            throws ServletException, IOException {
        if (error != null) {
            req.setAttribute("error", error);
        }
        req.getRequestDispatcher("/WEB-INF/views/index.jsp").forward(req, resp);
    }

    private void submit(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException, SQLException {
        String email = trim(req.getParameter("email"));
        String sujet = trim(req.getParameter("sujet"));
        String description = trim(req.getParameter("description"));

        String error = Validation.email(email);
        if (error == null) error = Validation.required(sujet, "sujet");
        if (error == null) error = Validation.max(sujet, 255, "sujet");
        if (error == null) error = Validation.required(description, "description");
        if (error == null) error = Validation.max(description, 2000, "description");

        if (error != null) {
            req.setAttribute("error", error);
            req.setAttribute("email", email);
            req.setAttribute("sujet", sujet);
            req.setAttribute("description", description);
            req.getRequestDispatcher("/WEB-INF/views/index.jsp").forward(req, resp);
            return;
        }

        Client client = service.findClient(email);
        if (client == null) {
            req.getSession().setAttribute("draft", new Draft(email, sujet, description));
            resp.sendRedirect(req.getContextPath() + "/support?action=register");
            return;
        }

        Ticket ticket = service.createTicket(email, sujet, description);
        resp.sendRedirect(req.getContextPath() + "/support?action=detail&id=" + ticket.getId());
    }

    private void showRegister(HttpServletRequest req, HttpServletResponse resp, String error)
            throws ServletException, IOException {
        Draft draft = (Draft) req.getSession().getAttribute("draft");
        if (draft == null) {
            resp.sendRedirect(req.getContextPath() + "/support?action=new");
            return;
        }
        req.setAttribute("draft", draft);
        if (error != null) {
            req.setAttribute("error", error);
        }
        req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
    }

    private void registerSubmit(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException, SQLException {
        Draft draft = (Draft) req.getSession().getAttribute("draft");
        if (draft == null) {
            resp.sendRedirect(req.getContextPath() + "/support?action=new");
            return;
        }

        String prenom = trim(req.getParameter("prenom"));
        String nom = trim(req.getParameter("nom"));
        String telephone = trim(req.getParameter("telephone"));

        String error = Validation.name(prenom, "prenom");
        if (error == null) error = Validation.name(nom, "nom");
        if (error == null) error = Validation.phone(telephone);

        if (error != null) {
            req.setAttribute("error", error);
            req.setAttribute("prenom", prenom);
            req.setAttribute("nom", nom);
            req.setAttribute("telephone", telephone);
            showRegister(req, resp, error);
            return;
        }

        Ticket ticket = service.registerAndCreateTicket(draft.getEmail(), prenom, nom, telephone,
                draft.getSujet(), draft.getDescription());
        req.getSession().removeAttribute("draft");
        resp.sendRedirect(req.getContextPath() + "/support?action=detail&id=" + ticket.getId());
    }

    private void showList(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException, SQLException {
        List<Ticket> tickets = service.findAllTickets();
        req.setAttribute("tickets", tickets);
        req.getRequestDispatcher("/WEB-INF/views/list.jsp").forward(req, resp);
    }

    private void showDetail(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException, SQLException {
        String idValue = trim(req.getParameter("id"));
        Ticket ticket = null;
        String error = null;
        try {
            if (idValue == null || idValue.isBlank()) {
                error = "Identifiant de demande manquant.";
            } else {
                ticket = service.findTicket(Long.parseLong(idValue));
                if (ticket == null) {
                    error = "Demande introuvable.";
                }
            }
        } catch (NumberFormatException e) {
            error = "Identifiant de demande invalide.";
        }
        if (ticket == null) {
            req.setAttribute("error", error);
            req.getRequestDispatcher("/WEB-INF/views/not-found.jsp").forward(req, resp);
            return;
        }
        req.setAttribute("ticket", ticket);
        req.getRequestDispatcher("/WEB-INF/views/confirmation.jsp").forward(req, resp);
    }

    private static String trim(String value) {
        return value == null ? null : value.trim();
    }
}
