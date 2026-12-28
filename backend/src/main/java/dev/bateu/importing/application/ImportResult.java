package dev.bateu.importing.application;

/**
 * Resumo de uma importação de extrato.
 *
 * @param imported   transações novas gravadas no banco
 * @param duplicates transações ignoradas porque já existiam (mesma empresa + mesmo id do banco)
 */
public record ImportResult(int imported, int duplicates) {
}
