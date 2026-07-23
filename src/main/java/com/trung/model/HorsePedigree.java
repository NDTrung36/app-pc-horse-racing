package com.trung.model;

import java.util.Objects;

public class HorsePedigree {
    private String sire;
    private String dam;
    private String grandsire;
    private String granddam;
    private String maternalGrandsire;
    private String maternalGranddam;

    public HorsePedigree() {
    }

    public String getSire() {
        return sire;
    }

    public void setSire(String sire) {
        this.sire = sire;
    }

    public String getDam() {
        return dam;
    }

    public void setDam(String dam) {
        this.dam = dam;
    }

    public String getGrandsire() {
        return grandsire;
    }

    public void setGrandsire(String grandsire) {
        this.grandsire = grandsire;
    }

    public String getGranddam() {
        return granddam;
    }

    public void setGranddam(String granddam) {
        this.granddam = granddam;
    }

    public String getMaternalGrandsire() {
        return maternalGrandsire;
    }

    public void setMaternalGrandsire(String maternalGrandsire) {
        this.maternalGrandsire = maternalGrandsire;
    }

    public String getMaternalGranddam() {
        return maternalGranddam;
    }

    public void setMaternalGranddam(String maternalGranddam) {
        this.maternalGranddam = maternalGranddam;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        HorsePedigree pedigree = (HorsePedigree) o;
        return Objects.equals(sire, pedigree.sire) &&
                Objects.equals(dam, pedigree.dam) &&
                Objects.equals(grandsire, pedigree.grandsire) &&
                Objects.equals(granddam, pedigree.granddam) &&
                Objects.equals(maternalGrandsire, pedigree.maternalGrandsire) &&
                Objects.equals(maternalGranddam, pedigree.maternalGranddam);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sire, dam, grandsire, granddam, maternalGrandsire, maternalGranddam);
    }

    @Override
    public String toString() {
        return "HorsePedigree{" +
                "sire='" + sire + '\'' +
                ", dam='" + dam + '\'' +
                ", grandsire='" + grandsire + '\'' +
                ", granddam='" + granddam + '\'' +
                ", maternalGrandsire='" + maternalGrandsire + '\'' +
                ", maternalGranddam='" + maternalGranddam + '\'' +
                '}';
    }
}
