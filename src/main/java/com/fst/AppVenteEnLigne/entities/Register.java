package com.fst.AppVenteEnLigne.entities;

public class Register {
	
	private String email;
	private String password;
    private String nameU;
    public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getPassword() {
		return password;
	}
	public void setPassword(String password) {
		this.password = password;
	}
	public String getNameU() {
		return nameU;
	}
	public void setNameU(String nameU) {
		this.nameU = nameU;
	}
	public Register(String nameU, String email,String password) {
		this.nameU=nameU;
		this.email=email;
		this.password=password;
	}
	public Register() {
}
}