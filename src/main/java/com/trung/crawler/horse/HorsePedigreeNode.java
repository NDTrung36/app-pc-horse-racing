package com.trung.crawler.horse;

public class HorsePedigreeNode {
    private String sire;
    private String dam;
    private String grandsire;
    private String granddam;
    private String maternalGrandsire;
    private String maternalGranddam;

    public HorsePedigreeNode() {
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
    public String toString() {
        return "HorsePedigreeNode{" +
                "sire='" + sire + '\'' +
                ", dam='" + dam + '\'' +
                ", grandsire='" + grandsire + '\'' +
                ", granddam='" + granddam + '\'' +
                ", maternalGrandsire='" + maternalGrandsire + '\'' +
                ", maternalGranddam='" + maternalGranddam + '\'' +
                '}';
    }
}
