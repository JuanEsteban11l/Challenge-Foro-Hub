package com.aluracursos.forohub.api;

import com.aluracursos.forohub.api.repository.UserRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional // Deshace los cambios después de cada prueba
class ForoHubApiTest {

	private static final String USUARIO = """
			{"login": "ana", "clave": "clave-de-prueba"}""";
	private static final String TOPICO = """
			{"title": "Duda con Spring", "content": "¿Cómo uso JPA?"}""";

	@Autowired
	private MockMvc mvc;

	@Autowired
	private UserRepository userRepository;

	private String token;

	@BeforeEach
	void iniciarSesion() throws Exception {
		enviar(post("/api/auth/registro"), USUARIO).andExpect(status().isCreated());
		String respuesta = enviar(post("/api/auth/login"), USUARIO)
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();
		token = "Bearer " + JsonPath.read(respuesta, "$.token");
	}

	@Test
	void sinTokenNoSePuedeEntrar() throws Exception {
		mvc.perform(get("/api/topics")).andExpect(status().isUnauthorized());
		mvc.perform(get("/api/topics").header("Authorization", "Bearer falso")).andExpect(status().isUnauthorized());
	}

	@Test
	void laClaveSeGuardaCifrada() {
		assertNotEquals("clave-de-prueba", userRepository.findByLogin("ana").orElseThrow().getClave());
	}

	@Test
	void rechazaUnaClaveIncorrecta() throws Exception {
		enviar(post("/api/auth/login"), """
				{"login": "ana", "clave": "otra-clave"}""").andExpect(status().isUnauthorized());
		enviar(post("/api/auth/login"), """
				{"login": "nadie", "clave": "otra-clave"}""").andExpect(status().isUnauthorized());
	}

	@Test
	void noPermiteDosUsuariosIguales() throws Exception {
		enviar(post("/api/auth/registro"), USUARIO).andExpect(status().isConflict());
	}

	@Test
	void creaConsultaEditaYBorraUnTopico() throws Exception {
		String ruta = enviar(post("/api/topics").header("Authorization", token), TOPICO)
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.title").value("Duda con Spring"))
				.andReturn().getResponse().getHeader("Location");

		mvc.perform(get(ruta).header("Authorization", token)).andExpect(status().isOk());

		enviar(put(ruta).header("Authorization", token), """
				{"title": "Resuelto", "content": "Era una anotación"}""")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.title").value("Resuelto"));

		mvc.perform(delete(ruta).header("Authorization", token)).andExpect(status().isNoContent());
		mvc.perform(get(ruta).header("Authorization", token)).andExpect(status().isNotFound());
	}

	@Test
	void rechazaTopicosRepetidosOVacios() throws Exception {
		enviar(post("/api/topics").header("Authorization", token), TOPICO).andExpect(status().isCreated());
		enviar(post("/api/topics").header("Authorization", token), TOPICO).andExpect(status().isConflict());
		enviar(post("/api/topics").header("Authorization", token), """
				{"title": " ", "content": "algo"}""")
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.title").value("es obligatorio"));
	}

	private ResultActions enviar(MockHttpServletRequestBuilder peticion, String json) throws Exception {
		return mvc.perform(peticion.contentType(MediaType.APPLICATION_JSON).content(json));
	}
}
