package ledger.api.replication;

/**
@param success       true if the entries were accepted 
@param conflictHint  on failure: the index the leader should retry from / 0 on success.
 **/

public record AppendOutcome(boolean success, long conflictHint) {}
