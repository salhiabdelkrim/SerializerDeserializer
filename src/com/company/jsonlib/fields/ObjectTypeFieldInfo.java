package com.company.jsonlib.fields;

import com.company.jsonlib.instrospectors.SerialisationIntrospector;
import java.lang.reflect.Field;

public class ObjectTypeFieldInfo extends FieldInfo {

    public ObjectTypeFieldInfo(Field field){
        super(field);
    }

    // method to get the value of the object field from an instance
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


    // method to convert the object field value to JSON representation
    @Override
    public String toJson(Object value) {
        SerialisationIntrospector reflector = new SerialisationIntrospector(value);
        return "{" + reflector.toJson(value) + "}";
    }

}
