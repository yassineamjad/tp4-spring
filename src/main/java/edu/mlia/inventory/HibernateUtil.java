package edu.mlia.inventory;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import java.util.function.Function;

final class HibernateUtil {
    private HibernateUtil() {
    }

    static SessionFactory open() {
        Configuration configuration = new Configuration().configure()
                .addAnnotatedClass(Salle.class).addAnnotatedClass(Machine.class);
        String url = System.getenv("DB_URL");
        if (url != null && !url.isBlank()) {
            configuration.setProperty("hibernate.connection.url", url);
            configuration.setProperty("hibernate.connection.username", required("DB_USERNAME"));
            configuration.setProperty("hibernate.connection.password", required("DB_PASSWORD"));
            configuration.setProperty("hibernate.hbm2ddl.auto", "update");
        }
        return configuration.buildSessionFactory();
    }

    private static String required(String variable) {
        String value = System.getenv(variable);
        if (value == null) {
            throw new IllegalStateException("Configuration manquante : " + variable);
        }
        return value;
    }

    static <T> T transaction(SessionFactory factory, Function<Session, T> action) {
        try (Session session = factory.openSession()) {
            var transaction = session.beginTransaction();
            try {
                T result = action.apply(session);
                transaction.commit();
                return result;
            } catch (RuntimeException failure) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw failure;
            }
        }
    }
}
