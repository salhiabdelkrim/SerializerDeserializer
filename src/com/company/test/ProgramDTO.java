package com.company.test;
// Completer

import com.company.jsonlib.annotations.FieldName;

public class ProgramDTO {
    private String name;
    private String code;
    private int domain;
    private boolean limited;
    @FieldName(override = "Courses")
    private CoursDTO[] composition;


    // constructors, getters, setters
    public ProgramDTO() {
        // no-arg constructor required for deserialization
    }
    
    public ProgramDTO(String name, String code, int domain, boolean limited, CoursDTO[] composition) {
        this.name = name;
        this.code = code;
        this.domain = domain;
        this.limited = limited;
        this.composition = composition;
    }

    public void setName(String name) {
        this.name = name;
    }
    public void setCode(String code) {
        this.code = code;
    }
    public void setDomain(int domain) {
        this.domain = domain;
    }
    public void setLimited(boolean limited) {
        this.limited = limited;
    }
    public void setComposition(CoursDTO[] composition) {
        this.composition = composition;
    }
    public String getName() {
        return name;
    }
    public String getCode() {
        return code;
    }
    public int getDomain() {
        return domain;
    }
    public boolean isLimited() {
        return limited;
    }
    public CoursDTO[] getComposition() {
        return composition;
    }

    @Override
    public String toString() {
          return "ProgramDTO{" +
                "name='" + name + '\'' +
                ", code='" + code + '\'' +
                ", domain=" + domain +
                ", limited=" + limited +
                ", composition=" + java.util.Arrays.toString(composition) +
                '}';
    } 
}