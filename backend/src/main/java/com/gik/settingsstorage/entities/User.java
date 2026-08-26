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
@Table(name = "\"users\"")
public class User {
    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "account_id", nullable = false)
    private int id;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @ManyToMany
    @JoinTable(
            name = "user_application",
            joinColumns = @JoinColumn(name = "account_id"),
            inverseJoinColumns = @JoinColumn(name = "application_id")
    )
    @JsonManagedReference
    private List<Application> applications;

    @JsonBackReference
    @OneToOne
    @MapsId
    @JoinColumn(name = "account_id")
    private Account account;

    public User() {
    }

    public User(String firstName, List<Application> applications) {
        this.firstName = firstName;
        this.applications = applications;
    }

    public User(Account account) {
        this.firstName = account.getLogin();
        this.lastName = account.getLogin();
        this.account = new Account(
                account.getId(),
                account.getEmail(),
                account.getLogin(),
                account.getPassword(),
                account.getRole()
        );
    }

    public void addApplications(Application application) {
        if (this.applications == null) {
            this.applications = new ArrayList<>();
        }

        this.applications.add(application);
        application.addUser(this);
    }
}
