package ledger.api.replication;

public enum EntryType {
    /** Written by a new leader at the start of its term; carries no command. Value 0 on the wire. */
    NOOP,
    /** A client command (encoded by M4). Value 1 on the wire. */
    COMMAND;

    public static EntryType fromWire(int v) {
        return v == 0 ? NOOP : COMMAND;
    }

    public int toWire() {
        return this == NOOP ? 0 : 1;
    }
}
