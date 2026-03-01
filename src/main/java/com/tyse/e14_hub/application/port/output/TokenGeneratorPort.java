package com.tyse.e14_hub.application.port.output;

public interface TokenGeneratorPort {

    String generateToken(String username, String rol);
}
