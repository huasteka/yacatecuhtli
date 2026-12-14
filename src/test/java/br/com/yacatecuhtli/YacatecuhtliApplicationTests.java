package br.com.yacatecuhtli;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootTest
@EnableAsync(proxyTargetClass = true)
public class YacatecuhtliApplicationTests {

    @Test
    public void contextLoads() {
        // It should pass
    }

}
