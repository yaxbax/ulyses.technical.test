package com.septeo.ulyses.technical.test.repository;

import com.septeo.ulyses.technical.test.entity.Vehicle;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Implementation of the VehicleRepository interface.
 * This class provides the implementation for all vehicle-related operations.
 *
 * <p>Read queries {@code JOIN FETCH} the brand so it is loaded in the same SQL
 * query (no N+1), even though {@code Vehicle.brand} is mapped as {@code LAZY}.
 */
@Repository
public class VehicleRepositoryImpl implements VehicleRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<Vehicle> findAll() {
        return entityManager.createQuery(
                        "SELECT v FROM Vehicle v JOIN FETCH v.brand", Vehicle.class)
                .getResultList();
    }

    @Override
    public Optional<Vehicle> findById(Long id) {
        try {
            Vehicle vehicle = entityManager.createQuery(
                            "SELECT v FROM Vehicle v JOIN FETCH v.brand WHERE v.id = :id", Vehicle.class)
                    .setParameter("id", id)
                    .getSingleResult();
            return Optional.of(vehicle);
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }

    @Override
    public Vehicle save(Vehicle vehicle) {
        if (vehicle.getId() == null) {
            entityManager.persist(vehicle);
            return vehicle;
        } else {
            return entityManager.merge(vehicle);
        }
    }

    @Override
    public void deleteById(Long id) {
        String stringQuery = "DELETE FROM Vehicle v WHERE v.id = :id";
        entityManager.createQuery(stringQuery)
                .setParameter("id", id)
                .executeUpdate();
    }

}
