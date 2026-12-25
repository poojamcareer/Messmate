package com.messmate;

// What the server answers after a successful login
public record LoginResponse(String token, UserInfo user) { }
