package com.septeo.ulyses.technical.test.support;

import com.septeo.ulyses.technical.test.entity.Brand;
import com.septeo.ulyses.technical.test.entity.Sales;
import com.septeo.ulyses.technical.test.entity.Vehicle;

import java.lang.reflect.Constructor;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Test factory for JPA entities.
 *
 * <p>The entities only expose a protected no-arg constructor (required by Hibernate,
 * not meant to be called by application code), so this helper instantiates them via
 * reflection and populates them through their public setters.
 */
public final class TestEntities {

    private TestEntities() {
    }

    public static Brand brand(Long id, String name) {
        Brand brand = newInstance(Brand.class);
        brand.setId(id);
        brand.setName(name);
        brand.setDescription("desc");
        return brand;
    }

    public static Vehicle vehicle(Long id, String model, Brand brand) {
        Vehicle vehicle = newInstance(Vehicle.class);
        vehicle.setId(id);
        vehicle.setModel(model);
        vehicle.setBrand(brand);
        return vehicle;
    }

    public static Sales sale(Vehicle vehicle, LocalDate saleDate, BigDecimal price) {
        Sales sale = newInstance(Sales.class);
        sale.setVehicle(vehicle);
        sale.setSaleDate(saleDate);
        sale.setPrice(price);
        return sale;
    }

    private static <T> T newInstance(Class<T> type) {
        try {
            Constructor<T> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot instantiate " + type.getSimpleName(), e);
        }
    }
}
