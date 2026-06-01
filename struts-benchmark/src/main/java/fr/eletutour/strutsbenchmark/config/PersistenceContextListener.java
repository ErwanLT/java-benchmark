package fr.eletutour.strutsbenchmark.config;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;

public class PersistenceContextListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        SchemaInitializer.initialize();
        Jpa.entityManager().close();
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        Jpa.close();
    }
}
