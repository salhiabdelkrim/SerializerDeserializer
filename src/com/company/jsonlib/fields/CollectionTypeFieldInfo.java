package com.company.jsonlib.fields;

import com.company.jsonlib.instrospectors.SerialisationIntrospector;
import java.lang.reflect.Field;
import java.util.Collection;

public class CollectionTypeFieldInfo extends FieldInfo {

    private SerialisationIntrospector reflector;

    public CollectionTypeFieldInfo(Field field){
        super(field);
    }

    // method to get the value of the collection field from an instance
    @Override
    public Object getValue(Object instance){
        try {
            this.getField().setAccessible(true);
            return this.getField().get(instance);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public String getName(){
        return super.getName();
    }

    // method to convert the collection field value to JSON representation
    @Override
    public String toJson(Object value) {
        if (value == null) {
            return "null";
        }
        
        StringBuilder jsonBuilder = new StringBuilder();
        jsonBuilder.append("[");
        
        // Handle arrays
        if (value.getClass().isArray()) {
            Object[] array = (Object[]) value;
            for (int i = 0; i < array.length; i++) {
                if (i > 0) {
                    jsonBuilder.append(",");
                }
                Object element = array[i];
                if (element == null) {
                    jsonBuilder.append("null");
                } else if (isSimpleType(element.getClass())) {
                    // For simple types, use SimpleTypeFieldInfo logic
                    jsonBuilder.append(serializeSimpleValue(element));
                } else {
                    // For complex types, serialize recursively
                    this.reflector = new SerialisationIntrospector(element);
                    jsonBuilder.append("{").append(reflector.toJson(element)).append("}");
                }
            }
        } 
        // Handle Collections
        else if (value instanceof Collection) {
            Collection<?> collection = (Collection<?>) value;
            boolean first = true;
            for (Object element : collection) {
                if (!first) {
                    jsonBuilder.append(",");
                }
                first = false;
                if (element == null) {
                    jsonBuilder.append("null");
                } else if (isSimpleType(element.getClass())) {
                    jsonBuilder.append(serializeSimpleValue(element));
                } else {
                    this.reflector = new SerialisationIntrospector(element);
                    jsonBuilder.append("{").append(reflector.toJson(element)).append("}");
                }
            }
        }
        
        jsonBuilder.append("]");
        return jsonBuilder.toString();
    }
    
    private boolean isSimpleType(Class<?> type) {
        if (type == null) return false;
        if (type.isPrimitive()) return true;
        if (type.isEnum()) return true;
        if (String.class.equals(type)) return true;
        if (Number.class.isAssignableFrom(type)) return true;
        if (Boolean.class.equals(type)) return true;
        if (Character.class.equals(type)) return true;
        return false;
    }
    
    private String serializeSimpleValue(Object value) {
        if (value == null) {
            return "null";
        }
        if (value instanceof String || value instanceof Character) {
            String s = value.toString().replace(" ", "_");
            return "\"" + escape(s) + "\"";
        }
        if (value instanceof Number || value instanceof Boolean) {
            return value.toString();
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