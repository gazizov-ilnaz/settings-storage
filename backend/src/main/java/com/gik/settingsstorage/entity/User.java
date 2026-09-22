package com.gik.settingsstorage.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "users")
public class User {
    @Id
    @Column(name = "account_id", nullable = false)
    private int id;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @OneToMany(mappedBy = "user")
    @JsonManagedReference
    private List<Application> applications;

    @JsonBackReference
    @OneToOne
    @MapsId
    @JoinColumn(name = "account_id")
    private Account account;

    public User() {
    }

    public User(String firstName, String lastName, Account account) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.account = new Account(
                account.getId(),
                account.getEmail(),
                account.getLogin(),
                account.getPassword(),
                account.getRole()
        );
    }
}
