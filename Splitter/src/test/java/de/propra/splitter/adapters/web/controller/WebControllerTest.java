package de.propra.splitter.adapters.web.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

import de.propra.splitter.adapters.web.controller.helpers.WithMockOAuth2User;
import de.propra.splitter.application.services.ApiService;
import de.propra.splitter.application.services.GruppenService;
import de.propra.splitter.application.services.PersonenService;
import de.propra.splitter.domain.model.person.Person;
import de.propra.splitter.adapters.web.controller.config.SecurityConfig;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

@Import(SecurityConfig.class)
@WebMvcTest(WebController.class)
class WebControllerTest {

  @Autowired
  MockMvc mvc;

  @MockBean
  PersonenService personenService;

  @MockBean
  GruppenService gruppenService;

  @MockBean
  ApiService apiService;

  OAuth2AuthenticationToken auth;
  @BeforeEach
  void createUser() {
    auth = mock(OAuth2AuthenticationToken.class);
    OAuth2User user = mock(OAuth2User.class);

    when(auth.getPrincipal()).thenReturn(user);
    when(user.getAttribute("login")).thenReturn("TestUser");
    when(auth.getPrincipal().getAttribute("login")).thenReturn("TestUser");

    personenService.login(auth);
  }

  private String getAuthName() {
    return auth.getPrincipal().getAttribute("login").toString();
  }

  @Test
  @WithMockOAuth2User(login = "TestUser")
  @DisplayName("Home Page works")
  void test1() throws Exception {

    when(gruppenService.getPersonenByGruppenId(anyInt())).thenReturn(
        List.of(new Person("Julian")));

    mvc.perform(MockMvcRequestBuilders.get("/home"))
        .andExpect(MockMvcResultMatchers.status().isOk())
        .andExpect(MockMvcResultMatchers.view().name("index")).andReturn();
  }

  @Test
  @WithMockOAuth2User(login = "TestUser")
  @DisplayName("Redirect after login Page works")
  void test2() throws Exception {

    when(gruppenService.getPersonenByGruppenId(anyInt())).thenReturn(
        List.of(new Person( "Julian")));

    mvc.perform(MockMvcRequestBuilders.get("/"))
        .andExpect(MockMvcResultMatchers.status().is3xxRedirection()).andReturn();
  }


  @Test
  @WithMockOAuth2User(login = "TestUser")
  @DisplayName("Logged in user can create a new gruppe")
  void canCreateGruppeWhenLoggedIn() throws Exception {

    mvc.perform(MockMvcRequestBuilders.post("/addGruppe")
            .with(csrf())
            .param("name", "TestGruppe1")
            .param("personen", new ArrayList<String>().toString()))
        .andExpect(MockMvcResultMatchers.redirectedUrl("/home"))
        .andReturn();

    mvc.perform(MockMvcRequestBuilders.get("/home"))
        .andExpect(MockMvcResultMatchers.view().name("index"))
        .andExpect(MockMvcResultMatchers.model().attribute("user", getAuthName()))
        .andReturn();

    verify(gruppenService).addGruppe(any(), any());
  }

  @Test
  @DisplayName("User that is not logged in cannot create new Gruppe")
  void cannotCreateGruppeWhenNotLoggedIn() throws Exception {

    mvc.perform(
            MockMvcRequestBuilders.post("/addGruppe").with(csrf()).param("name", "TestGruppe1"))
        .andExpect(
            MockMvcResultMatchers.redirectedUrl("http://localhost/oauth2/authorization/github"))
        .andReturn();


    verifyNoMoreInteractions(gruppenService);
  }

  @Test
  // TODO: Wir erhalten hier ein 404, dass sollte eher ein 400 sein, außerdem ist die Error Message auch nicht wirklich sinnvoll
  @WithMockOAuth2User(login = "User")
  @DisplayName("User cannot add a negative Ausgabe")
  void cannotAddNegativeAusgabe() throws Exception {
    mvc.perform(MockMvcRequestBuilders.post("/gruppe/addAusgabe?id=0")
            .with(csrf())
            .param("ausgabe", "sender=User&description=Blub&value=-2&empfaengers=Bob"))
        .andExpect(MockMvcResultMatchers.status().isBadRequest());
  }

  @Test
  @WithMockOAuth2User(login = "User")
  @DisplayName("Cannot add Ausgabe with no receipients")
  void cannotAddAusgabeOhneEmpfaenger() throws Exception {
    mvc.perform(MockMvcRequestBuilders.post("/gruppe/addAusgabe?id=0")
            .with(csrf())
            .param("ausgabe", "sender=User&description=Blub&value=22"))
        .andExpect(MockMvcResultMatchers.status().isBadRequest())
        .andReturn();
  }

  @Test
  @WithMockOAuth2User(login = "User")
  @DisplayName("Cannot add Ausgabe with no sender")
  void cannotAddAusgabeOhneSender() throws Exception {
    mvc.perform(MockMvcRequestBuilders.post("/gruppe/addAusgabe?id=0")
            .with(csrf())
            .param("ausgabe", "description=Blub&value=22&empfaengers=Bob"))
        .andExpect(MockMvcResultMatchers.status().isBadRequest())
        .andReturn();
  }
}