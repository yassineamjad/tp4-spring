package edu.mlia.inventory;

import org.hibernate.Session;
import java.util.List;
import java.util.Optional;

class Dao<T> {
    private final Class<T> model;

    Dao(Class<T> model) {
        this.model = model;
    }

    void create(Session session, T value) {
        session.persist(value);
    }

    Optional<T> find(Session session, long id) {
        return Optional.ofNullable(session.find(model, id));
    }

    List<T> all(Session session) {
        var query = session.getCriteriaBuilder().createQuery(model);
        query.select(query.from(model));
        return session.createQuery(query).getResultList();
    }

    boolean delete(Session session, long id) {
        var entity = find(session, id);
        entity.ifPresent(session::remove);
        return entity.isPresent();
    }
}
