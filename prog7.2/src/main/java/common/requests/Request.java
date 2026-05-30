package common.requests;

import java.io.Serializable;

public abstract class Request implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String commandName;
    private final long timestamp;

    public Request(String commandName) {
        this.commandName = commandName;
        this.timestamp = System.currentTimeMillis();
    }

    public String getCommandName() {
        return commandName;
    }

    public long getTimestamp() {
        return timestamp;
    }
}