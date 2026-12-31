package ledger.api.replication;

/**
 * Result of {@link LogStore#matchAndAppend}.
 *
 * @param success       true if the entries were accepted (or were already present)
 * @param conflictHint  on failure: the index the leader should retry from (the follower's suggested nextIndex),
 *                      always between 1 and prevIndex. 0 on success.
 */
public record AppendOutcome(boolean success, long conflictHint) {}
