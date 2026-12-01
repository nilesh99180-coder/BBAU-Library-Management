package com.library.util;

public class GeneratePasswordHash {

    public static void main(String[] args) throws Exception {

        String newPassword = "12345678";

        String hashedPassword =
                PasswordUtil.hashPassword(newPassword);

        System.out.println("New Password Hash:");
        System.out.println(hashedPassword);
    }
}
