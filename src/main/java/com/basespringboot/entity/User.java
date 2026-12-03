package com.basespringboot.entity;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "users")
@Getter
@Setter
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "username", nullable = false, unique = true)
    private String username;

    // Never a plaintext password: PBKDF2 hash stored as
    // "<iterations>$<salt hex>$<hash hex>"
    @Column(name = "password", nullable = false)
    private String password;
}
