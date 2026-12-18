package com.primuscity.workforce.crdt;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public record CrdtStateVector(
    String elementId,
    long timestampLww, // Last-Write-Wins Register timestamp
    String value
) {}

@Service
public class CrdtSyncEngine {

    private final Map<String, CrdtStateVector> stateMap = new ConcurrentHashMap<>();

    public CrdtStateVector mergeLwwRegister(String elementId, long clientTimestamp, String clientValue) {
        return stateMap.compute(elementId, (key, existing) -> {
            if (existing == null || clientTimestamp > existing.timestampLww()) {
                return new CrdtStateVector(elementId, clientTimestamp, clientValue);
            }
            return existing; // Retain latest timestamp state (LWW-Element-Set CRDT)
        });
    }
}
