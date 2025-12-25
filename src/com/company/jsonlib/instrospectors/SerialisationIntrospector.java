package com.company.jsonlib.instrospectors;

import java.lang.reflect.Field;

public class SerialisationIntrospector extends Introspector {

    private Object instance;



    public SerialisationIntrospector(Object instance){
        // fill different inherited fields
        super(instance);
        this.instance = instance;
    }

    // method to convert the instance to JSON representation
   
    public String toJson(Object instance){

        SerialisationIntrospector reflector = new SerialisationIntrospector(instance);
        return reflector.introspect();

    }

    // main introspection method
    private String introspect() {
        StringBuilder jsonBuilder = new StringBuilder();
        // Process simple fields
        jsonBuilder.append(simpleTypeIntrospect());
        // Process object fields
        jsonBuilder.append(objectTypeIntrospect());
        // Process collection fields
        jsonBuilder.append(collectionTypeIntrospect());
        return jsonBuilder.toString();
    }

    // helper method to process simple fields
    private String simpleTypeIntrospect(){
        StringBuilder jsonBuilder = new StringBuilder();
        this.simpleFields.forEach(fieldInfo -> {
            try {
                Field field = fieldInfo.getField();
                field.setAccessible(true);
                if (fieldInfo.isIgnored()) {
                    return; // Skip ignored fields
                }
                Object value = field.get(instance);
                String jsonValue = fieldInfo.toJson(value);
                if (jsonBuilder.length() > 0) {
                    jsonBuilder.append(",");
                }
                jsonBuilder.append("\"").append(fieldInfo.getName()).append("\":").append(jsonValue);
                
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        });
        // add comma if there are more fields to process
        if ( !this.objectFields.isEmpty() || !this.collectionFields.isEmpty()) jsonBuilder.append(",");
        return jsonBuilder.toString();
    }

    // helper method to process object fields
    private String objectTypeIntrospect(){
        StringBuilder jsonBuilder = new StringBuilder();
        this.objectFields.forEach(fieldInfo -> {
            try {
                Field field = fieldInfo.getField();
                field.setAccessible(true);
                if (fieldInfo.isIgnored()) {
                    return; // Skip ignored fields
                }
                Object value = field.get(instance);
                String jsonValue = fieldInfo.toJson(value);
                if (jsonBuilder.length() > 0) {
                    jsonBuilder.append(",");
                }
                jsonBuilder.append("\"").append(fieldInfo.getName()).append("\":").append(jsonValue);
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        });
        return jsonBuilder.toString();
    }


    // helper method to process collection fields
    private String collectionTypeIntrospect(){
        StringBuilder jsonBuilder = new StringBuilder();
        this.collectionFields.forEach(fieldInfo -> {
            try {
                Field field = fieldInfo.getField();
                field.setAccessible(true);
                if (fieldInfo.isIgnored()) {
                    return; // Skip ignored fields
                }
                Object value = field.get(instance);
                String jsonValue = fieldInfo.toJson(value);
                if (jsonBuilder.length() > 0) {
                    jsonBuilder.append(",");
                }
                jsonBuilder.append("\"").append(fieldInfo.getName()).append("\":").append(jsonValue);
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        });
        return jsonBuilder.toString();
    }

}
