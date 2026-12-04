package es.angeldam.celestialmanager.model.entity;

import java.util.Objects;

public class Rocket {
    private int idRocket;
    private String name;
    private int fuelTank;
    private String moduleList;

    public Rocket(int idRocket, String name, int fuelTank, String moduleList) {
        this.idRocket = idRocket;
        this.name = name;
        this.fuelTank = fuelTank;
        this.moduleList = moduleList;
    }

    public int getIdRocket() {
        return idRocket;
    }

    public void setIdRocket(int idRocket) {
        this.idRocket = idRocket;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getFuelTank() {
        return fuelTank;
    }

    public void setFuelTank(int fuelTank) {
        this.fuelTank = fuelTank;
    }

    public String getModuleList() {
        return moduleList;
    }

    public void setModuleList(String moduleList) {
        this.moduleList = moduleList;
    }

    @Override
    public String toString() {
        return "Rocket{" +
                "idRocket=" + idRocket +
                ", name='" + name + '\'' +
                ", fuelTank=" + fuelTank +
                ", moduleList='" + moduleList + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Rocket rocket)) return false;
        return idRocket == rocket.idRocket;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(idRocket);
    }
}