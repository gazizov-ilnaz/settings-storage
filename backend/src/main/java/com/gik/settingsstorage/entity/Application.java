package com.gik.settingsstorage.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "applications")
public class Application {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "active", nullable = false)
    @JsonIgnore
    private boolean active = true;

    @ManyToOne
    @JoinColumn(name = "account_id", nullable = false)
    @JsonBackReference // Breaks the loop
    private User user;

    @OneToMany(mappedBy = "application")
    @JsonManagedReference
    private List<Setting> settings;

    public Application() {
    }
}
