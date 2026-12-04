package es.angeldam.celestialmanager.model.entity;

import es.angeldam.celestialmanager.model.entity.enums.Nationality;
import java.util.Objects;

public class Astronaut {
    private int idAstronaut;
    private String name;
    private Nationality nationality;
    private boolean onActive;
    private boolean training_complete;

    public Astronaut() {
    }

    public Astronaut(int idAstronaut, String name, Nationality nationality, boolean onActive, boolean training_complete) {
        this.idAstronaut = idAstronaut;
        this.name = name;
        this.nationality = nationality;
        this.onActive = onActive;
        this.training_complete = training_complete;
    }

    public int getIdAstronaut() {
        return idAstronaut;
    }

    public void setIdAstronaut(int idAstronaut) {
        this.idAstronaut = idAstronaut;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Nationality getNationality() {
        return nationality;
    }

    public void setNationality(Nationality nationality) {
        this.nationality = nationality;
    }

    public boolean isOnActive() {
        return onActive;
    }

    public void setOnActive(boolean onActive) {
        this.onActive = onActive;
    }

    public boolean isTraining_complete() {
        return training_complete;
    }

    public void setTraining_complete(boolean training_complete) {
        this.training_complete = training_complete;
    }

    @Override
    public String toString() {
        return "Astronaut{" +
                "idAstronaut=" + idAstronaut +
                ", name='" + name + '\'' +
                ", nationality=" + nationality +
                ", onActive=" + onActive +
                ", training_complete=" + training_complete +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Astronaut astronaut)) return false;
        return idAstronaut == astronaut.idAstronaut;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(idAstronaut);
    }
}
