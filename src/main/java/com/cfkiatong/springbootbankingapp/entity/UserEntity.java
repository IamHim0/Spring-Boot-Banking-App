package com.cfkiatong.springbootbankingapp.entity;

import com.cfkiatong.springbootbankingapp.dto.UserStatus;
import com.cfkiatong.springbootbankingapp.dto.Role;
import com.cfkiatong.springbootbankingapp.exception.business.UserInactiveException;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "Users")
public class    UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID userId;
    @Column(nullable = false)
    private String firstName;
    @Column(nullable = false)
    private String lastName;
    @Column(nullable = false)
    private String email;
    @Column(nullable = false)
    private String username;
    @Column(nullable = false)
    private String password;
    @ElementCollection(fetch = FetchType.EAGER)
    @Enumerated(EnumType.STRING)
    private Set<Role> roles;
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private UserStatus userStatus;
    @OneToMany(mappedBy = "accountOwner", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Account> accounts;
    @Column(nullable = false)
    private int failedLoginAttempts = 0;
    @Column
    private LocalDateTime unlocksAt = null;

    public UserEntity() {

    }

    public UserEntity(String firstName, String lastName, String email, String username, String password, Set<Role> roles, List<Account> accounts) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.username = username;
        this.password = password;
        this.roles = roles;
        this.userStatus = UserStatus.ACTIVE;
        this.accounts = accounts;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID id) {
        this.userId = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Set<Role> getRoles() {
        return roles;
    }

    public void setRoles(Set<Role> roles) {
        this.roles = roles;
    }

    public List<Account> getAccounts() {
        return accounts;
    }

    public void setAccounts(List<Account> accounts) {
        this.accounts = accounts;
    }

    public UserStatus getUserStatus() {
        return userStatus;
    }

    public void assertActive() {
        if (this.userStatus != UserStatus.ACTIVE) {
            throw new UserInactiveException(this.username);
        }
    }

    public int getFailedLoginAttempts() {
        return failedLoginAttempts;
    }

    public void setFailedLoginAttempts(int failedLoginAttempts) {
        this.failedLoginAttempts = failedLoginAttempts;
    }

    public LocalDateTime getUnlocksAt() {
        return unlocksAt;
    }

    public void setUnlocksAt(LocalDateTime unlocksAt) {
        this.unlocksAt = unlocksAt;
    }

    public void activateUser() {
        this.userStatus = UserStatus.ACTIVE;
    }

    public void disableUser() {
        this.userStatus = UserStatus.DISABLED;
    }

    public void lockUser() {
        this.userStatus = UserStatus.LOCKED;
    }

    public void deleteUser() {
        this.userStatus = UserStatus.DELETED;
    }

}