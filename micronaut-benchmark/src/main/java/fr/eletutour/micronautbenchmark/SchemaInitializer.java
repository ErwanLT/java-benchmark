package fr.eletutour.micronautbenchmark;

import io.micronaut.context.event.StartupEvent;
import io.micronaut.runtime.event.annotation.EventListener;
import jakarta.inject.Singleton;
import jakarta.transaction.Transactional;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Équivalent de spring.sql.init.mode=always : exécute schema.sql au démarrage,
 * avant que le serveur HTTP n'accepte la première requête.
 * Le DataSource injecté par Micronaut est contextuel : il fournit la connexion
 * de la transaction en cours, d'où le @Transactional.
 */
@Singleton
public class SchemaInitializer {

    private final DataSource dataSource;

    public SchemaInitializer(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @EventListener
    @Transactional
    void onStartup(StartupEvent event) {
        try (Statement statement = dataSource.getConnection().createStatement()) {
            statement.execute("RUNSCRIPT FROM 'classpath:/schema.sql'");
        } catch (SQLException e) {
            throw new IllegalStateException("Impossible d'initialiser la base", e);
        }
    }
}
