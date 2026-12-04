package es.angeldam.celestialmanager.model.entity;
import es.angeldam.celestialmanager.model.entity.enums.Office;
import java.util.Objects;

public class Project {
    private int idProject;
    private String objective;
    private Office office;
    private CelestialBody celestialBody;

    public Project() {
    }

    public Project(int idProject, String objective, Office office, CelestialBody celestialBody) {
        this.idProject = idProject;
        this.objective = objective;
        this.office = office;
        this.celestialBody = celestialBody;
    }

    public int getIdProject() {
        return idProject;
    }

    public void setIdProject(int idProject) {
        this.idProject = idProject;
    }

    public String getObjective() {
        return objective;
    }

    public void setObjective(String objective) {
        this.objective = objective;
    }

    public Office getOffice() {
        return office;
    }

    public void setOffice(Office office) {
        this.office = office;
    }

    public CelestialBody getCelestialBody() {
        return celestialBody;
    }

    public void setCelestialBody(CelestialBody celestialBody) {
        this.celestialBody = celestialBody;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Project project)) return false;
        return idProject == project.idProject;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(idProject);
    }

    @Override
    public String toString() {
        return "Project{" +
                "idProject=" + idProject +
                ", objective='" + objective + '\'' +
                ", office=" + office +
                ", celestialBody=" + celestialBody +
                '}';
    }
}