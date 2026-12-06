package com.mazen.gateway.application;

public record ModelStatus(String name, double costPer1k, int latencyMs, int quality, boolean up) {
}
