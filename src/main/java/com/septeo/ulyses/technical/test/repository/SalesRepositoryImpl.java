package com.septeo.ulyses.technical.test.repository;

import com.septeo.ulyses.technical.test.entity.Sales;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Implementation of the SalesRepository interface.
 * This class provides the implementation for all sales-related operations.
 *
 * <p>All read queries eagerly fetch the {@code vehicle} and its {@code brand} through
 * {@code JOIN FETCH}, so a single SQL query is issued (no N+1) even though those
 * associations are mapped as {@code LAZY}.
 */
@Repository
public class SalesRepositoryImpl implements SalesRepository {

    /**
     * Common fetch clause used to load a Sales together with everything required
     * to serialize it (the vehicle and the vehicle's brand).
     */
    private static final String SELECT_WITH_FETCH =
            "SELECT s FROM Sales s "
                    + "JOIN FETCH s.vehicle v "
                    + "JOIN FETCH v.brand b";

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<Sales> findAll() {
        return entityManager.createQuery(SELECT_WITH_FETCH, Sales.class)
                .getResultList();
    }

    @Override
    public Optional<Sales> findById(Long id) {
        try {
            Sales sale = entityManager.createQuery(SELECT_WITH_FETCH + " WHERE s.id = :id", Sales.class)
                    .setParameter("id", id)
                    .getSingleResult();
            return Optional.of(sale);
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }

    @Override
    public List<Sales> findByBrandId(Long brandId) {
        return entityManager.createQuery(SELECT_WITH_FETCH + " WHERE b.id = :brandId", Sales.class)
                .setParameter("brandId", brandId)
                .getResultList();
    }

    @Override
    public List<Sales> findByVehicleId(Long vehicleId) {
        return entityManager.createQuery(SELECT_WITH_FETCH + " WHERE v.id = :vehicleId", Sales.class)
                .setParameter("vehicleId", vehicleId)
                .getResultList();
    }
}
