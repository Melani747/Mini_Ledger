package ledger.api.replication;

import java.util.List;


public interface LogStore extends AutoCloseable {

    long lastIndex();

    long lastTerm();

    long termAt(long index);

    LogEntry get(long index);

    List<LogEntry> range(long from, int maxEntries);

    
    void append(LogEntry entry);

    
    AppendOutcome matchAndAppend(long prevIndex, long prevTerm, List<LogEntry> entries);

    default void markCommitted(long index) {}

    @Override
    void close();
}
