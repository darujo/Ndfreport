package ru.daru_jo.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;
import java.util.Objects;

@Data
@Entity
@Table(name = "users")
@NoArgsConstructor
@AllArgsConstructor
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "nik_name", unique = true)
    private String nikName;

    @Column(name = "password")
    private String password;

    @Column(name = "password_change")
    private Boolean passwordChange;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    @Column(name = "patronymic")
    private String patronymic;


    @Column(name = "block", nullable = false)
    private boolean block;

    @Column(name = "code_email")
    private String codeEmail;

    @Column(name = "email")
    private String email;

    @Column(name = "email_new", nullable = false)
    private String newEmail;

    @Column(name = "send_code")
    private Timestamp sendCode;

    @Column(name = "recovery")
    private Boolean recovery;

    @Column(name = "is_admin")
    private Boolean admin;

    @Column(name = "use_nik", unique = true)
    private String nikUse;

    @Column(name = "phone")
    private String phone;

    public User(Long id,
                String nikName,
                String password,
                String firstName,
                String lastName,
                String patronymic,
                Boolean passwordChange,
                boolean block,
                String codeEmail,
                String email,
                String newEmail,
                Timestamp sendCode,
                Boolean recovery,
                Boolean admin,
                String nikUse,
                String phone
    ) {
        this.id = id;
        this.nikName = nikName;
        this.password = password;
        this.firstName = firstName;
        this.lastName = lastName;
        this.patronymic = patronymic;
        this.passwordChange = passwordChange;
        this.block = block;
        this.codeEmail = codeEmail;
        this.email = email;
        this.newEmail = newEmail;
        this.sendCode = sendCode;
        this.recovery = recovery;
        this.nikUse = nikUse;
        this.admin = admin;
        this.phone = phone;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return Objects.equals(id, user.id) && Objects.equals(nikName, user.nikName) && Objects.equals(password, user.password) && Objects.equals(firstName, user.firstName) && Objects.equals(lastName, user.lastName) && Objects.equals(patronymic, user.patronymic) && Objects.equals(email, user.email) && Objects.equals(newEmail, user.newEmail);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, nikName, password, firstName, lastName, patronymic, email, newEmail);
    }
}

