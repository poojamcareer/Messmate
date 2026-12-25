package com.messmate;

// The safe version of a user that we send to the browser (never the password)
public record UserInfo(
        Long id,
        String name,
        String email,
        String phone,
        String roomNo,
        String employeeId,
        Role role
) {
    public static UserInfo from(User user) {
        return new UserInfo(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getPhone(),
                user.getRoom() != null ? user.getRoom().getRoomNo() : null,
                user.getEmployeeId(),
                user.getRole()
        );
    }
}
