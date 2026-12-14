package br.com.yacatecuhtli.core;

import br.com.six2six.fixturefactory.Fixture;
import br.com.six2six.fixturefactory.processor.Processor;
import br.com.yacatecuhtli.AbstractApplicationSpec;
import jakarta.persistence.Embeddable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import java.util.List;

public abstract class AbstractRepositorySpec extends AbstractApplicationSpec {

    @Autowired
    protected TestEntityManager entityManager;

    protected <T> T createPersistedObject(Class<T> entity, String template) {
        return Fixture.from(entity).uses(entityManagerProcessor()).gimme(template);
    }

    protected <T> List<T> createPersistedObjectList(Class<T> entity, String template, int quantity) {
        return Fixture.from(entity).uses(entityManagerProcessor()).gimme(quantity, template);
    }

    protected <E> E getObject(Class<E> entity, Integer entityId) {
        return entityManager.getEntityManager().find(entity, entityId);
    }

    protected <E> void persist(E entity) {
        entityManager.getEntityManager().persist(entity);
    }

    protected <E> void persist(List<E> entityList) {
        for (E entity : entityList) {
            entityManager.getEntityManager().persist(entity);
        }
    }

    // fixture-factory's HibernateProcessor calls Session.save, which Hibernate 7 removed
    private Processor entityManagerProcessor() {
        return value -> {
            if (!value.getClass().isAnnotationPresent(Embeddable.class)) {
                entityManager.getEntityManager().persist(value);
            }
        };
    }

}
