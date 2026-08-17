package com.nexusenroll.auth;

import com.nexusenroll.auth.api.AuthResource;
import com.nexusenroll.auth.config.CorsFeature;
import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.SeBootstrap;
import jakarta.ws.rs.core.Application;

import java.util.Optional;
import java.util.Set;

@ApplicationPath("/api")
public class AuthApplication extends Application {

    @Override
    public Set<Class<?>> getClasses() {
        return Set.of(AuthResource.class);
    }

    public static void main(String[] args) throws InterruptedException {
        int port = Optional.ofNullable(System.getenv("PORT"))
                .map(Integer::valueOf)
                .orElse(8081);

        SeBootstrap.Configuration config = SeBootstrap.Configuration.builder()
                .property(SeBootstrap.Configuration.PORT, port)
                .build();

        SeBootstrap.start(new AuthApplication(), config).thenAccept(instance -> {
            System.out.println("Auth Service running on http://localhost:" + port + "/api");
        });

        Thread.currentThread().join();
    }
}
