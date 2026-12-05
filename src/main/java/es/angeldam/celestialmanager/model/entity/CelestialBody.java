package es.angeldam.celestialmanager.model.entity;

import es.angeldam.celestialmanager.model.entity.enums.Category;
import es.angeldam.celestialmanager.model.entity.enums.Orbit;

import java.util.Objects;

public class CelestialBody {
    private String celestialBodyName;
    private Double mass;
    private Double radius;
    private Orbit orbit;
    private Category category;

    public CelestialBody() {
    }

    public CelestialBody(String celestialBodyName, Double mass, Double radius, Orbit orbit, Category category) {
        this.celestialBodyName = celestialBodyName;
        this.mass = mass;
        this.radius = radius;
        this.orbit = orbit;
        this.category = category;
    }

    public String getCelestialBodyName() {
        return celestialBodyName;
    }

    public void setCelestialBodyName(String celestialBodyName) {
        this.celestialBodyName = celestialBodyName;
    }

    public Double getMass() {
        return mass;
    }

    public void setMass(Double mass) {
        this.mass = mass;
    }

    public Double getRadius() {
        return radius;
    }

    public void setRadius(Double radius) {
        this.radius = radius;
    }

    public Orbit getOrbit() {
        return orbit;
    }

    public void setOrbit(Orbit orbit) {
        this.orbit = orbit;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    @Override
    public String toString() {
        return "CelestialBody{" +
                "celestialBodyName='" + celestialBodyName + '\'' +
                ", mass=" + mass +
                ", radius=" + radius +
                ", orbit=" + orbit +
                ", category=" + category +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof CelestialBody that)) return false;
        return Objects.equals(celestialBodyName, that.celestialBodyName);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(celestialBodyName);
    }
}