package com.gik.settingsstorage.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "settings")
public class Setting {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "value", nullable = false)
    private String value;

    @Column(name = "active", nullable = false)
    @JsonIgnore
    private boolean active = true;

    @ManyToOne
    @JoinColumn(name = "application_id", nullable = false)
    @JsonBackReference // Breaks the loop
    private Application application;

    public Setting() {
    }

    public Setting(String name, String value, Application application) {
        this.name = name;
        this.value = value;
        this.application = application;
    }
}
