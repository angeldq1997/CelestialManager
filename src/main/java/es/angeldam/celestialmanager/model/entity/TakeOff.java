package es.angeldam.celestialmanager.model.entity;

import java.sql.Date;
import java.util.Objects;

public class TakeOff {
    private int idTakeOff;
    private Project project;
    private Rocket rocket;
    private Date takeOffDate;
    private Date returnDate;

    public TakeOff() {
    }

    public TakeOff(int idTakeOff, Project project, Rocket rocket, Date takeOffDate, Date returnDate) {
        this.idTakeOff = idTakeOff;
        this.project = project;
        this.rocket = rocket;
        this.takeOffDate = takeOffDate;
        this.returnDate = returnDate;
    }

    public int getIdTakeOff() {
        return idTakeOff;
    }

    public void setIdTakeOff(int idTakeOff) {
        this.idTakeOff = idTakeOff;
    }

    public Project getProject() {
        return project;
    }

    public void setProject(Project project) {
        this.project = project;
    }

    public Rocket getRocket() {
        return rocket;
    }

    public void setRocket(Rocket rocket) {
        this.rocket = rocket;
    }

    public Date getTakeOffDate() {
        return takeOffDate;
    }

    public void setTakeOffDate(Date takeOffDate) {
        this.takeOffDate = takeOffDate;
    }

    public Date getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(Date returnDate) {
        this.returnDate = returnDate;
    }

    @Override
    public String toString() {
        return "TakeOff{" +
                "idTakeOff=" + idTakeOff +
                ", project=" + project +
                ", rocket=" + rocket +
                ", takeOffDate=" + takeOffDate +
                ", returnDate=" + returnDate +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof TakeOff takeOff)) return false;
        return idTakeOff == takeOff.idTakeOff;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(idTakeOff);
    }
}