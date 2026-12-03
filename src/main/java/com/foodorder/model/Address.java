package com.foodorder.model;

public class Address {
    private int addressId;
    private int userId;
    private String country;
    private String street;
    private String city;
    private String state;
    private String postalCode;

    public int getAddressId() { return addressId; }
    public void setAddressId(int addressId) { this.addressId = addressId; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    public String getStreet() { return street; }
    public void setStreet(String street) { this.street = street; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getPostalCode() { return postalCode; }
    public void setPostalCode(String postalCode) { this.postalCode = postalCode; }
    public String getFullAddress() {
        return street + ", " + postalCode + " " + city + ", " + state + ", " + country;
    }
}
