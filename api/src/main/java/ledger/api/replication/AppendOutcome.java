package ledger.api.replication;


public record AppendOutcome(boolean success, long conflictHint) {}
