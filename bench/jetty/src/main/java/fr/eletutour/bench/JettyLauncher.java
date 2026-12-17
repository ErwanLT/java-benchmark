package fr.eletutour.bench;

import org.eclipse.jetty.ee10.webapp.WebAppContext;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.ServerConnector;

/**
 * Déploie un WAR à la racine d'un Jetty embarqué, comme le fait jetty:run-war, sans Maven autour.
 * Usage : java -cp "lib/*" fr.eletutour.bench.JettyLauncher chemin/vers/app.war [port]
 */
public class JettyLauncher {

    public static void main(String[] args) throws Exception {
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 8080;
        Server server = new Server();
        WebAppContext webApp = new WebAppContext();
        webApp.setContextPath("/");
        webApp.setWar(args[0]);
        // Un déploiement en échec arrête le processus au lieu de laisser un port ouvert qui ne répond pas.
        webApp.setThrowUnavailableOnStartupException(true);
        server.setHandler(webApp);
        try {
            server.start();
            // Jetty ouvre son socket avant de déployer l'application : le système accepterait alors
            // des connexions TCP pendant que Struts démarre encore. On n'ouvre le port qu'une fois
            // le déploiement terminé, comme Spring Boot et Quarkus.
            ServerConnector connector = new ServerConnector(server);
            connector.setPort(port);
            server.addConnector(connector);
            connector.start();
        } catch (Exception e) {
            e.printStackTrace();
            server.stop();
            System.exit(1);
        }
        server.join();
    }
}
