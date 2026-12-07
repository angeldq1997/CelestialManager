package es.angeldam.celestialmanager.model.entity;

import java.sql.Date;
import java.util.Objects;

public class Assignment {
    private int idAssignment;
    private Astronaut astronaut;
    private Rocket rocket;
    private Date plannedDate;
    private Astronaut leader;

    public Assignment() {
    }

    public Assignment(int idAssignment, Astronaut astronaut, Rocket rocket, Date plannedDate, Astronaut leader) {
        this.idAssignment = idAssignment;
        this.astronaut = astronaut;
        this.rocket = rocket;
        this.plannedDate = plannedDate;
        this.leader = leader;
    }

    public int getIdAssignment() {
        return idAssignment;
    }

    public void setIdAssignment(int idAssignment) {
        this.idAssignment = idAssignment;
    }

    public Astronaut getAstronaut() {
        return astronaut;
    }

    public void setAstronaut(Astronaut astronaut) {
        this.astronaut = astronaut;
    }

    public Rocket getRocket() {
        return rocket;
    }

    public void setRocket(Rocket rocket) {
        this.rocket = rocket;
    }

    public Date getPlannedDate() {
        return plannedDate;
    }

    public void setPlannedDate(Date plannedDate) {
        this.plannedDate = plannedDate;
    }

    public Astronaut getLeader() {
        return leader;
    }

    public void setLeaderId(Astronaut leader) {
        this.leader = leader;
    }

    @Override
    public String toString() {
        return "Assignment{" +
                "idAssignment=" + idAssignment +
                ", astronaut=" + astronaut +
                ", rocket=" + rocket +
                ", plannedDate=" + plannedDate +
                ", leader=" + leader.getName() +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Assignment that)) return false;
        return idAssignment == that.idAssignment;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(idAssignment);
    }
}