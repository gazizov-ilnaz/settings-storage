package com.gik.settingsstorage.entities;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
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

    @ManyToMany
    @JoinTable(
            name = "user_application",
            joinColumns = @JoinColumn(name = "application_id"),
            inverseJoinColumns = @JoinColumn(name = "account_id")
    )
    @JsonBackReference // Breaks the loop
    private List<User> users;

    @OneToMany(mappedBy = "application")
    @JsonManagedReference
    private List<Setting> settings;

    public Application() {
    }

    public Application(String name) {
        this.name = name;
    }

    public Application(String name, List<Setting> settings) {
        this.name = name;
        this.settings = settings;
    }

    public void addSetting(Setting setting) {
        if (this.settings == null) {
            this.settings = new ArrayList<>();
        }

        this.settings.add(setting);
        setting.setApplication(this);
    }

    public void addUser(User user) {
        if (this.users == null) {
            this.users = new ArrayList<>();
        }

        this.users.add(user);
    }
}
