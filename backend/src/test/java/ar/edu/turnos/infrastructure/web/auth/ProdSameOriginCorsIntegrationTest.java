package ar.edu.turnos.infrastructure.web.auth;

import ar.edu.turnos.integration.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "CORS_ORIGIN=http://localhost:5173")
@AutoConfigureMockMvc
@ActiveProfiles({"test", "prod"})
class ProdSameOriginCorsIntegrationTest extends AbstractIntegrationTest {
    @Autowired
    private MockMvc mvc;

    @Test
    void postSameOriginDetrasDeProxySinForwardedProtoNoEsRechazadoPorCorsEnProd() throws Exception {
        mvc.perform(post("http://clinica-ficticia.test:8080/api/auth/login")
                        .header("Origin", "https://clinica-ficticia.test")
                        .contentType(APPLICATION_JSON)
                        .content("{\"email\":\"usuario-ficticio@ejemplo.test\",\"password\":\"clave-ficticia\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }

    @Test
    void getSaludDetrasDeProxySinForwardedProtoNoEsRechazadoPorCorsEnProd() throws Exception {
        mvc.perform(get("http://clinica-ficticia.test:8080/api/health")
                        .header("Origin", "https://clinica-ficticia.test"))
                .andExpect(status().isOk())
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }
}
