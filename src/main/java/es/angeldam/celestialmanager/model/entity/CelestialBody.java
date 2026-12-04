package es.angeldam.celestialmanager.model.entity;

import es.angeldam.celestialmanager.model.entity.enums.Category;
import es.angeldam.celestialmanager.model.entity.enums.Orbit;

import java.util.Objects;

public class CelestialBody {
    private String celestialBodyName;
    private float radius;
    private float mass;
    private Orbit orbit;
    private Category category;

    public CelestialBody() {
    }

    public CelestialBody(String celestialBodyName, float radius, float mass, Orbit orbit, Category category) {
        this.celestialBodyName = celestialBodyName;
        this.radius = radius;
        this.mass = mass;
        this.orbit = orbit;
        this.category = category;
    }

    public String getCelestialBodyName() {
        return celestialBodyName;
    }

    public void setCelestialBodyName(String celestialBodyName) {
        this.celestialBodyName = celestialBodyName;
    }

    public float getRadius() {
        return radius;
    }

    public void setRadius(float radius) {
        this.radius = radius;
    }

    public float getMass() {
        return mass;
    }

    public void setMass(float mass) {
        this.mass = mass;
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
                ", radius=" + radius +
                ", mass=" + mass +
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
