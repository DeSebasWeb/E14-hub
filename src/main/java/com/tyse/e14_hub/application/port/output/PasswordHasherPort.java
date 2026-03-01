package com.tyse.e14_hub.application.port.output;

public interface PasswordHasherPort {

    String hash(String rawPassword);

    boolean matches(String rawPassword, String encodedPassword);
}
