package com.nexusenroll.auth.config;

import jakarta.ws.rs.core.Feature;
import jakarta.ws.rs.core.FeatureContext;

public class CorsFeature implements Feature {
    @Override
    public boolean configure(FeatureContext context) {
        // context.register(CorsFilter.class);
        return true;
    }
}