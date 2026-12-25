package com.messmate;

// The JSON the profile page sends. The email and the room cannot be changed here.
public record ProfileRequest(
        String name,
        String phone,
        String employeeId   // used for admin accounts only
) { }
