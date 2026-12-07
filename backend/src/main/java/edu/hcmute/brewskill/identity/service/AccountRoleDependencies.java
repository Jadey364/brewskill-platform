package edu.hcmute.brewskill.identity.service;

/**
 * Read-only provider contract. Caller holds the target identity lock in the same transaction.
 * Historical references are conservatively protected; no downstream records are changed.
 */
public interface AccountRoleDependencies {
    boolean hasReferences(Long userId);
}
