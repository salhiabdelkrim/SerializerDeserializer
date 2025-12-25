package com.company.jsonlib.fields;

import java.lang.reflect.Field;

public class SimpleTypeFieldInfo extends FieldInfo {



    public SimpleTypeFieldInfo(Field field){
        super(field);
    
    }

    // method to get the value of the simple field from an instance
    @Override
    public Object getValue(Object instance) {
        try {
           
            return this.getField().get(instance);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    // method to convert the simple field value to JSON representation
    @Override
    public String toJson(Object value) {
        String json="";
        if (value == null) {
            return "null";
        }
        if (value instanceof String || value instanceof Character) {
            String s = value.toString().replace(" ", "_");
            json += "\"" + escape(s) + "\"";
            return json;
        }
        if (value instanceof Number || value instanceof Boolean) {
            json += value;
            return json;
        }
        String s = value.toString().replace(" ", "_");
        return "\"" + escape(s) + "\"";
    }

    private String escape(String s) {
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
