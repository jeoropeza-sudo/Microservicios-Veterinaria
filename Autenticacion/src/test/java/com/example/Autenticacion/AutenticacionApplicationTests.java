package com.example.Autenticacion;

import com.example.Autenticacion.Client.UsuarioCliente;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
		"spring.datasource.url=jdbc:h2:mem:auth_test;MODE=MySQL;DB_CLOSE_DELAY=-1",
		"spring.datasource.driver-class-name=org.h2.Driver",
		"spring.jpa.hibernate.ddl-auto=validate",
		"jwt.secret=test-secret-for-authentication-tests-123456789",
		"ms.usuarios.url=http://localhost:8087/api/usuarios"
})
class AutenticacionApplicationTests {

	@MockitoBean
	private UsuarioCliente usuarioCliente;

	@Test
	void contextLoads() {
	}

}
