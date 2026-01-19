package com.fst.AppVenteEnLigne.entities;

public class AuthResponse {

    private String token;
    private String type = "Bearer";
    private Long id;
    private String email;
    private String nameU;
    private String nameR;
   
    private String phone;
    private String address;
    private String city;
    private String postalCode;

    
    public AuthResponse(String token, String type, Long id, String email,
                        String nameU, String nameR, String phone, String address,
                        String city, String postalCode) {
        this.token = token;
        this.type = type;
        this.id = id;
        this.email = email;
        this.nameU = nameU;
        this.nameR = nameR;
        this.phone = phone;
        this.address = address;
        this.city = city;
        this.postalCode = postalCode;
    }

    
    public AuthResponse(String token, String type, Long id, String email,
                        String nameU, String nameR) {
        this(token, type, id, email, nameU, nameR, null, null, null, null);
    }

   
    public AuthResponse() {}

    
    public String getToken() {
        return token;
    }
    
    public void setToken(String token) {
        this.token = token;
    }

    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }

    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }

    public String getNameU() {
        return nameU;
    }
    
    public void setNameU(String nameU) {
        this.nameU = nameU;
    }

    public String getNameR() {
        return nameR;
    }
    
    public void setNameR(String nameR) {
        this.nameR = nameR;
    }

    // ✅ Nouveaux getters et setters
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }
    
    public void setAddress(String address) {
        this.address = address;
    }

    public String getCity() {
        return city;
    }
    
    public void setCity(String city) {
        this.city = city;
    }

    public String getPostalCode() {
        return postalCode;
    }
    
    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }
}