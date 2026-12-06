package br.com.aluguel;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "app.dados-exemplo.habilitado=false")
class SistemaAluguelApplicationTests {

    @Test
    void contextLoads() {
    }
}
