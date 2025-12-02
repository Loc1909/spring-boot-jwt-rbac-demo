//package com.example.demo.training.entity;
//
//import jakarta.persistence.*;
//
//import java.util.HashSet;
//import java.util.Set;
//
//@Entity
//public class Student {
//    @Id
//    private Integer id;
//
//    private String name;
//
//    @OneToOne
//    @JoinColumn(name = "profile_id")
//    private Profile profile;
//
//    @ManyToOne
//    @JoinColumn(name = "class_id")
//    private ClassRoom classRoom;
//
//    @ManyToMany
//    @JoinTable(name = "enroll", joinColumns = @JoinColumn(name = "student_id"),
//            inverseJoinColumns = @JoinColumn(name = "course_id"))
//    private Set<Course> courses = new HashSet<>();
//}
