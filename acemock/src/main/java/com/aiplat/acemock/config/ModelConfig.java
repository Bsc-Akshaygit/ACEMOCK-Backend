package com.aiplat.acemock.config;

import org.springframework.stereotype.Component;

@Component
public class ModelConfig {

    private volatile String model = "qwen/qwen3.8-27b";

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }
}
