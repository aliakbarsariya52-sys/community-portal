package com.aliakbar.community;

import jakarta.persistence.*;

@Entity
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String email;
    private String jamaat;

    public Member() {}

    public Member(String name, String email, String jamaat) {
        this.name = name;
        this.email = email;
        this.jamaat = jamaat;
    }

    public Long getId() { return id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getJamaat() { return jamaat; }
    public void setJamaat(String jamaat) { this.jamaat = jamaat; }
}