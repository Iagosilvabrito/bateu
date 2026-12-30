package dev.bateu.reconciliation.application;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "bateu.reconciliation")
public record ReconciliationProperties(int daysBefore, int daysAfter) {
}
