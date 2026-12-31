package ledger.api.replication;

import java.util.List;

/**
 * Durable, append-only log (owner: M4; consumed by M2). This interface is a LEAF: it never calls back into
 * any other module, so callers (M2) may invoke it while holding their own lock.
 * Thread-safe: all methods may be called from several threads.
 *
 * <p>Conventions: indexes start at 1. Index 0 is a sentinel "before the first entry" with term 0.
 * The same behaviour is checked for every implementation by ledger.testkit.LogStoreContractTest.
 */
public interface LogStore extends AutoCloseable {

    /** Index of the last entry, 0 if the log is empty. */
    long lastIndex();

    /** Term of the last entry, 0 if the log is empty. */
    long lastTerm();

    /** Term of the entry at {@code index}: 0 for index 0, -1 if {@code index > lastIndex()}. */
    long termAt(long index);

    /** @throws java.util.NoSuchElementException if index is not in [1, lastIndex()] */
    LogEntry get(long index);

    /** Up to {@code maxEntries} entries starting at {@code from} (>= 1), in order; empty if from > lastIndex(). */
    List<LogEntry> range(long from, int maxEntries);

    /**
     * Leader path: append one entry. Requires {@code entry.index() == lastIndex() + 1} (else
     * IllegalArgumentException). Must be DURABLE when it returns (see the log.fsync switch).
     */
    void append(LogEntry entry);

    /**
     * Follower path (Raft's AppendEntries receiver rules 2-4):
     * <ol>
     *   <li>If there is no entry at {@code prevIndex}, or its term differs from {@code prevTerm}: return
     *       {@code AppendOutcome(false, hint)} and change nothing. hint = lastIndex()+1 if prevIndex is beyond the
     *       log, otherwise the first index of the conflicting term; always in [1, prevIndex].</li>
     *   <li>Otherwise, for each incoming entry: if an entry with the same index and the same term already exists,
     *       skip it (idempotent); if the term differs, truncate that entry and everything after it, then append.</li>
     *   <li>Never truncate when the batch is merely shorter than the existing log.</li>
     * </ol>
     * {@code prevIndex == 0} always matches. Incoming entries must be contiguous starting at prevIndex+1.
     * Truncating an index at or below {@link #markCommitted(long)} is a safety violation: throw IllegalStateException.
     */
    AppendOutcome matchAndAppend(long prevIndex, long prevTerm, List<LogEntry> entries);

    /** M2 tells the store the highest index known committed, so it can assert it is never truncated. */
    default void markCommitted(long index) {}

    @Override
    void close();
}
