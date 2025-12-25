package com.company.test;

import com.company.jsonlib.annotations.FieldName;

// Completer
public class CoursDTO {
    
    private String code;
    @FieldName(override = "NomComplet")
    private String name;
    @FieldName(override = "DescriptionCours")
    private String description;
    private int maxStudents;


    //constructors, getters, setters
    
    public CoursDTO() {
        // no-arg constructor required for deserialization
    }

    public CoursDTO(String code, String name, String description, int maxStudents) {
        this.code = code;
        this.name = name;
        this.description = description;
        this.maxStudents = maxStudents;
    }

    public String getCode() {
        return code;
    }
    public void setCode(String code) {
        this.code = code;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public int getMaxStudents() {
        return maxStudents;
    }
    public void setMaxStudents(int maxStudents) {
        this.maxStudents = maxStudents;
    }

    @Override
    public String toString() {
        return "CoursDTO{" +
                "code='" + code + '\'' +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", maxStudents=" + maxStudents +
                '}';
    
    }
}
