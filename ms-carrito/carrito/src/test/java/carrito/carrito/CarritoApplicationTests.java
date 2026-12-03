package carrito.carrito;

import com.tienda.carrito.CarritoApplication;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = CarritoApplication.class, properties = {
		"spring.datasource.url=jdbc:h2:mem:carrito_test;MODE=MySQL;DB_CLOSE_DELAY=-1",
		"spring.datasource.driver-class-name=org.h2.Driver",
		"spring.jpa.hibernate.ddl-auto=validate",
		"spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect"
})
class CarritoApplicationTests {

	@Test
	void contextLoads() {
	}

}
