package org.mbesch.lab3.dto;

public class EnclosureRequest {
    private String name;
    private String allowedAnimalTypes;
    private Integer capacity;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAllowedAnimalTypes() {
        return allowedAnimalTypes;
    }

    public void setAllowedAnimalTypes(String allowedAnimalTypes) {
        this.allowedAnimalTypes = allowedAnimalTypes;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }
}
