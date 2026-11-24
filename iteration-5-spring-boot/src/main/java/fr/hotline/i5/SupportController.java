package fr.hotline.i5;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * Controleur Spring MVC (MVC 2).
 *
 * <p>Les URL sont declaratives, les parametres sont lies par Spring et les
 * formulaires valides par Bean Validation. Le controleur ne contient plus
 * de code HTML ni d'acces JDBC.</p>
 */
@Controller
public class SupportController {

    private static final String DRAFT = "draft";

    private final SupportService service;

    public SupportController(SupportService service) {
        this.service = service;
    }

    @GetMapping("/")
    public String index(Model model) {
        if (!model.containsAttribute("supportForm")) {
            model.addAttribute("supportForm", new SupportForm());
        }
        return "index";
    }

    @PostMapping("/support")
    public String submit(@Valid @ModelAttribute("supportForm") SupportForm form,
                         BindingResult binding, HttpSession session) {
        if (binding.hasErrors()) {
            return "index";
        }

        String email = form.getEmail().trim();
        if (!service.clientExiste(email)) {
            session.setAttribute(DRAFT, new Draft(email, form.getSujet().trim(), form.getDescription().trim()));
            return "redirect:/register";
        }

        Ticket ticket = service.createTicket(email, form.getSujet(), form.getDescription());
        return "redirect:/confirmation/" + ticket.getId();
    }

    @GetMapping("/register")
    public String register(Model model, HttpSession session) {
        Draft draft = (Draft) session.getAttribute(DRAFT);
        if (draft == null) {
            return "redirect:/";
        }
        model.addAttribute(DRAFT, draft);
        if (!model.containsAttribute("registerForm")) {
            model.addAttribute("registerForm", new RegisterForm());
        }
        return "register";
    }

    @PostMapping("/register")
    public String registerSubmit(@Valid @ModelAttribute("registerForm") RegisterForm form,
                                 BindingResult binding, HttpSession session, Model model) {
        Draft draft = (Draft) session.getAttribute(DRAFT);
        if (draft == null) {
            return "redirect:/";
        }
        if (binding.hasErrors()) {
            model.addAttribute(DRAFT, draft);
            return "register";
        }

        Ticket ticket = service.registerAndCreateTicket(draft.email(), form.getPrenom(), form.getNom(),
                form.getTelephone(), draft.sujet(), draft.description());
        session.removeAttribute(DRAFT);
        return "redirect:/confirmation/" + ticket.getId();
    }

    @GetMapping("/confirmation/{id}")
    public String confirmation(@PathVariable long id, Model model) {
        try {
            model.addAttribute("ticket", service.findTicket(id));
            return "confirmation";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", "Demande introuvable.");
            return "not-found";
        }
    }

    @GetMapping("/tickets")
    public String list(Model model) {
        List<Ticket> tickets = service.findAllTickets();
        model.addAttribute("tickets", tickets);
        return "list";
    }
}
