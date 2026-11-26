package pl.uczelnia.spedycja;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import pl.uczelnia.spedycja.model.Klient;

@SpringBootApplication
public class SpedycjaApplication {


	public static void main(String[] args) {



		Klient klient = new Klient(1L, "Company","123456789", "Email.gmail.com");
		klient = new Klient(2L, "dfgdgd","1234567887", "mailmail.gmail.com");
		klient = new Klient();
		klient.setEmail("asd@.asd.com");
		System.out.println(klient);

		SpringApplication.run(SpedycjaApplication.class, args);
	}

}
