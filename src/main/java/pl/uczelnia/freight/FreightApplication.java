package pl.uczelnia.freight;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import pl.uczelnia.freight.model.Client;

@SpringBootApplication
public class FreightApplication {

	public static void main(String[] args) {

		Client client = new Client(1L, "Company", "123456789", "email@gmail.com");
		client = new Client(2L, "Another Company", "1234567887", "mail@mail.com");
		client = new Client();
		client.setEmail("asd@asd.com");
		System.out.println(client);

		SpringApplication.run(FreightApplication.class, args);
	}

}
