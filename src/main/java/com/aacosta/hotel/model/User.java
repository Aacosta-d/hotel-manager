package com.aacosta.hotel.model;

/** A login. The password hash never leaves the service layer. */
public record User(int id, String email, Role role, boolean active) { }
