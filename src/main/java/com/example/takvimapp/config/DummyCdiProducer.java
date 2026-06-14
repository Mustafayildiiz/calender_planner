package com.example.takvimapp.config;

import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.inject.Produces;
import jakarta.persistence.EntityManager;

@Dependent
public class DummyCdiProducer {

    @Produces
    public EntityManager entityManager() {
        return null;
    }
}
