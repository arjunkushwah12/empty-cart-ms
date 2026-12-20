package com.emptycart.order_service.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class ShippingAddress {

    @Column(length=300)
    private Long sourceAddressId;

    @Column(name = "shipping_full_name", nullable = false, length = 100)
    private String fullName;

    @Column(name = "shipping_phone", nullable = false, length = 15)
    private String phone;

    @Column(name = "shipping_line1", nullable = false, length = 200)
    private String line1;

    @Column(name = "shipping_line2", length = 200)
    private String line2;

    @Column(name = "shipping_landmark", length = 150)
    private String landmark;

    @Column(name = "shipping_city", nullable = false, length = 100)
    private String city;

    @Column(name = "shipping_state", nullable = false, length = 100)
    private String state;

    @Column(name = "shipping_postal_code", nullable = false, length = 10)
    private String postalCode;

    @Column(name = "shipping_country", nullable = false, length = 60)
    private String country;

    @Column(name = "shipping_label", length = 20)
    private String label;

    @Column(name = "shipping_delivery_note", length=300)
    private String deliveryNote;

    protected ShippingAddress() {}

    public ShippingAddress(Long sourceAddressId, String fullName, String phone, String line1,
                           String line2, String landmark, String city, String state, String postalCode, String country, String label, String deliveryNote) {
        this.sourceAddressId = sourceAddressId;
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
        this.deliveryNote = deliveryNote;
    }

    public Long getSourceAddressId() { return sourceAddressId; }
    public String getFullName() { return fullName; }
    public String getPhone() { return phone; }
    public String getLine1() { return line1; }
    public String getLine2() { return line2; }
    public String getLandmark() { return landmark; }
    public String getCity() { return city; }
    public String getState() { return state; }
    public String getPostalCode() { return postalCode; }
    public String getCountry() { return country; }
    public String getLabel() { return label; }
    public String getDeliveryNote() { return deliveryNote; }
}
