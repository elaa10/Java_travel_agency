package ro.mpp2025.persistance.repository;

import ro.mpp2025.domain.Entity;

import java.util.Optional;

public interface IRepository<ID, E extends Entity<ID>> {


    E findOne(ID id);

    Iterable<E> findAll();

    boolean save(E entity);

    boolean delete(ID id);

    boolean update(E entity);
}

