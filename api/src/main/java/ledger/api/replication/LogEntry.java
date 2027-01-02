package ledger.api.replication;

import java.util.Arrays;


public record LogEntry(long index, long term, long stamp, EntryType type, byte[] payload) {

    public static LogEntry noop(long index, long term, long stamp) {
        return new LogEntry(index, term, stamp, EntryType.NOOP, new byte[0]);
    }

    public static LogEntry command(long index, long term, long stamp, byte[] payload) {
        return new LogEntry(index, term, stamp, EntryType.COMMAND, payload);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof LogEntry e
                && index == e.index
                && term == e.term
                && stamp == e.stamp
                && type == e.type
                && Arrays.equals(payload, e.payload);
    }

    @Override
    public int hashCode() {
        return 31 * (31 * (31 * Long.hashCode(index) + Long.hashCode(term)) + Long.hashCode(stamp)) + Arrays.hashCode(payload);
    }

    @Override
    public String toString() {
        return "LogEntry[index=" + index + ", term=" + term + ", stamp=" + stamp + ", type=" + type
                + ", payloadBytes=" + payload.length + "]";
    }
}
