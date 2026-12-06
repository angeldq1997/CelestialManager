package es.angeldam.celestialmanager.model.entity;

import es.angeldam.celestialmanager.model.entity.enums.Category;
import es.angeldam.celestialmanager.model.entity.enums.Orbit;

import java.util.Objects;

public class CelestialBody {
    private String celestialBodyName;
    private Double mass;
    private Double radius;
    private Category category;
    private Orbit orbit;

    public CelestialBody() {
    }

    public CelestialBody(String celestialBodyName, Double mass, Double radius, Category category, Orbit orbit) {
        this.celestialBodyName = celestialBodyName;
        this.mass = mass;
        this.radius = radius;
        this.category = category;
        this.orbit = orbit;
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

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public Orbit getOrbit() {
        return orbit;
    }

    public void setOrbit(Orbit orbit) {
        this.orbit = orbit;
    }

    @Override
    public String toString() {
        return "CelestialBody{" +
                "celestialBodyName='" + celestialBodyName + '\'' +
                ", mass=" + mass +
                ", radius=" + radius +
                ", category=" + category +
                ", orbit=" + orbit +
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