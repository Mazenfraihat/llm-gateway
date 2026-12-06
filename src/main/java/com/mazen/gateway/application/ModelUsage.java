package com.mazen.gateway.application;

public record ModelUsage(String model, int requests, int tokens, double cost) {
}
