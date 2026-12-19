package com.emptycart.user_service.domain;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(
        name = "user_addresses",
        indexes = @Index(name = "idx_user_addresses_user_active", columnList = "user_id, active"))
public class Address {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name="user_id",nullable = false)
    private User user;

    @Column(nullable = false,length=100)
    private String fullName;

    @Column(nullable = false,length=15)
    private String phone;

    @Column(nullable = false,length=200)
    private String line1;
    @Column(length=200)
    private String line2;

    @Column(length=150)
    private String landmark;

    @Column(nullable = false,length=100)
    private String city;

    @Column(nullable = false,length=100)
    private String state;

    @Column(nullable = false,length=10)
    private String postalCode;

    @Column(nullable = false,length=60)
    private String country;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false,length = 20)
    private AddressLabel label =  AddressLabel.HOME;

    @Column(name="is_default",nullable = false)
    private boolean isDefault;

    @Column(nullable = false)
    private boolean active = true;

    @Column(nullable = false,unique = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;


    protected Address() {}

    public Address(User user, String fullName, String phone, String line1, String line2,
                   String landmark, String city, String state, String postalCode,
                   String country, AddressLabel label, boolean isDefault) {
        this.user = user;
        this.fullName = fullName;
        this.phone = phone;
        this.line1 = line1;
        this.line2 = line2;
        this.landmark = landmark;
        this.city = city;
        this.state = state;
        this.postalCode = postalCode;
        this.country = country;
        this.label = label;
        this.isDefault = isDefault;
        this.active = true;
    }

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getLine1() { return line1; }
    public void setLine1(String line1) { this.line1 = line1; }
    public String getLine2() { return line2; }
    public void setLine2(String line2) { this.line2 = line2; }
    public String getLandmark() { return landmark; }
    public void setLandmark(String landmark) { this.landmark = landmark; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getPostalCode() { return postalCode; }
    public void setPostalCode(String postalCode) { this.postalCode = postalCode; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    public AddressLabel getLabel() { return label; }
    public void setLabel(AddressLabel label) { this.label = label; }
    public boolean isDefault() { return isDefault; }
    public void setDefault(boolean aDefault) { isDefault = aDefault; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
