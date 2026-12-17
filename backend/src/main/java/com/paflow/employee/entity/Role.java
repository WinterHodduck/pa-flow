package com.paflow.employee.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "role")
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "role_id")
    private Integer id;

    @Column(name = "role_name", nullable = false, length = 30)
    private String name;

    protected Role() {

    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
