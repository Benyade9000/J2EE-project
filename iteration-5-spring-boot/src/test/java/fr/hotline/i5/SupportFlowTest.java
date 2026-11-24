package fr.hotline.i5;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:hotline_i5_test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class SupportFlowTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void parcoursInscriptionPuisNouvelleDemande() throws Exception {
        // 1. Demande avec un e-mail inconnu : redirection vers l'inscription.
        MvcResult draft = mvc.perform(post("/support")
                        .param("email", "spring@exemple.fr")
                        .param("sujet", "Serveur lent")
                        .param("description", "Les reponses prennent plusieurs secondes."))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/register"))
                .andReturn();

        // 2. Formulaire d'inscription prerempli avec le brouillon.
        mvc.perform(get("/register").sessionAttr("draft",
                        new Draft("spring@exemple.fr", "Serveur lent", "Les reponses prennent plusieurs secondes.")))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Creer votre compte client")));

        // 3. Inscription : creation du client + du ticket.
        MvcResult created = mvc.perform(post("/register")
                        .sessionAttr("draft",
                                new Draft("spring@exemple.fr", "Serveur lent", "Les reponses prennent plusieurs secondes."))
                        .param("prenom", "Nadia")
                        .param("nom", "Rousseau")
                        .param("telephone", "0612345678"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/confirmation/*"))
                .andReturn();

        String location = created.getResponse().getRedirectedUrl();
        // 4. La confirmation affiche le ticket.
        mvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(view().name("confirmation"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Nadia Rousseau")));

        // 5. Le client est desormais connu : la demande suivante ne passe plus par l'inscription.
        mvc.perform(post("/support")
                        .param("email", "spring@exemple.fr")
                        .param("sujet", "Mot de passe")
                        .param("description", "Reinitialisation demandee."))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/confirmation/*"));

        // 6. La liste contient les deux demandes.
        mvc.perform(get("/tickets"))
                .andExpect(status().isOk())
                .andExpect(view().name("list"))
                .andExpect(model().attributeExists("tickets"));
    }

    @Test
    void formulaireInvalideRevientSurLaVueAvecLesErreurs() throws Exception {
        mvc.perform(post("/support")
                        .param("email", "pas-un-email")
                        .param("sujet", "")
                        .param("description", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attributeHasFieldErrors("supportForm", "email", "sujet", "description"));
    }
}
