package com.company.jsonlib.instrospectors;

import com.company.jsonlib.fields.CollectionTypeFieldInfo;
import com.company.jsonlib.fields.FieldInfo;
import com.company.jsonlib.fields.ObjectTypeFieldInfo;
import com.company.jsonlib.fields.SimpleTypeFieldInfo;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class Introspector  {
    protected Class<?> dtoType;
    protected List<FieldInfo> simpleFields;
    protected List<FieldInfo> objectFields;
    protected List<FieldInfo> collectionFields;

    public Introspector(Object instance){
        this(dtoTypeFromInstance(instance));
    }

        // New constructor to allow building introspector from a Class (used for deserialization)
        public Introspector(Class<?> dtoType){
        this.dtoType = dtoType;
        this.simpleFields = Arrays.stream(this.dtoType.getDeclaredFields())
            .filter(field -> !field.isSynthetic())
            .filter(field -> !field.getType().getName().startsWith("java.lang.reflect"))
            .filter(field -> isSimpleType(field.getType()))
            .map(field -> new SimpleTypeFieldInfo(field))
            .collect(Collectors.toList());

        this.objectFields = Arrays.stream(this.dtoType.getDeclaredFields())
            .filter(field -> !field.isSynthetic())
            .filter(field -> !field.getType().getName().startsWith("java.lang.reflect"))
            .filter(field -> isObjectType(field.getType()))
            .map(field -> new ObjectTypeFieldInfo(field))
            .collect(Collectors.toList());

        this.collectionFields = Arrays.stream(this.dtoType.getDeclaredFields())
            .filter(field -> !field.isSynthetic())
            .filter(field -> !field.getType().getName().startsWith("java.lang.reflect"))
            .filter(field -> isCollectionType(field.getType()))
            .map(field -> new CollectionTypeFieldInfo(field))
            .collect(Collectors.toList());
        }

    // helper to extract Class from an instance safely
    private static Class<?> dtoTypeFromInstance(Object instance) {
        if (instance == null) throw new IllegalArgumentException("instance cannot be null");
        return instance.getClass();
    }

    // type checking helpers
    private static boolean isSimpleType(Class<?> type) {
        if (type == null) return false;
        if (type.isPrimitive()) return true;
        if (type.isEnum()) return true;
        if (String.class.equals(type)) return true;
        if (Number.class.isAssignableFrom(type)) return true;
        if (Boolean.class.equals(type)) return true;
        if (Character.class.equals(type)) return true;
        return false;
    }

    // type checking helper for collections
    private static boolean isCollectionType(Class<?> type) {
        if (type == null) return false;
        // Check for arrays
        if (type.isArray()) return true;
        // Check for Collection implementations
        return java.util.Collection.class.isAssignableFrom(type);
    }

    // type checking helper for object types
    private static boolean isObjectType(Class<?> type) {
        return !isSimpleType(type) && !isCollectionType(type);
    }
}
