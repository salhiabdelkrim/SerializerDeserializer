package com.company.test;
import com.company.jsonlib.JsonTool;
import java.util.List;
// Completer
public class MainClass {



    public static void main(String[] args) {

      
        // Test serialization
        CoursDTO course1 = new CoursDTO("CS101", "Introduction to Computer Science", "Basics of CS", 100);
        CoursDTO course2 = new CoursDTO("MA101", "Calculus I", "Introduction to Calculus", 80);
        StudentDTO student = new StudentDTO(1, "John", "Doe", 20, "Male", List.of(course1, course2)); 
        ProgramDTO program = new ProgramDTO("Computer Science", "CS2025", 1, false, new CoursDTO[]{course1, course2});

        JsonTool jsonTool = new JsonTool();
        String studentJson = jsonTool.toJson(student);
        System.out.println("Serialized StudentDTO to JSON:");
        System.out.println(studentJson);
        String programJson = jsonTool.toJson(program);
        System.out.println("Serialized ProgramDTO to JSON:");
        System.out.println(programJson);
        System.out.println("Serialiazation CourseDTO to JSON:");
        String courseJson = jsonTool.toJson(course1);
        System.out.println(courseJson);
        System.out.println("Serialization Complete.");
        System.out.println("--------------------------------------------------");

        // Test deserialization
        String studentJsonString = studentJson;
        StudentDTO deserializedStudent = jsonTool.toDTO(studentJsonString, StudentDTO.class);
        System.out.println("Deserialized JSON to StudentDTO:");
        System.out.println(deserializedStudent);

        String programJsonString = programJson;
        ProgramDTO deserializedProgram = jsonTool.toDTO(programJsonString, ProgramDTO.class);
        System.out.println("Deserialized JSON to ProgramDTO:");
        System.out.println(deserializedProgram);

        String courseJsonString = courseJson;
        CoursDTO deserializedCourse = jsonTool.toDTO(courseJsonString, CoursDTO.class);
        System.out.println("Deserialized JSON to CourseDTO:");
        System.out.println(deserializedCourse);

        System.out.println("Deserialization Complete.");





        


      
    }
}
