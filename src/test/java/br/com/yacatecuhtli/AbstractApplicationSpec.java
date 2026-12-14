package br.com.yacatecuhtli;

import br.com.six2six.fixturefactory.Fixture;
import br.com.six2six.fixturefactory.loader.FixtureFactoryLoader;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.MockitoAnnotations;

import java.util.List;

public abstract class AbstractApplicationSpec {

    private static final String FIXTURE_TEMPLATE_PACKAGE = "br.com.yacatecuhtli.template";

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        FixtureFactoryLoader.loadTemplates(FIXTURE_TEMPLATE_PACKAGE);
    }

    protected <T> T createObject(Class<T> entity, String template) {
        return Fixture.from(entity).gimme(template);
    }

    protected <T> List<T> createObjectList(Class<T> entity, String template, int quantity) {
        return Fixture.from(entity).gimme(quantity, template);
    }

}
