package br.com.yacatecuhtli.core;

import org.junit.jupiter.api.BeforeEach;
import org.mockito.MockitoAnnotations;

public class AbstractCoreSpec {

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

}
