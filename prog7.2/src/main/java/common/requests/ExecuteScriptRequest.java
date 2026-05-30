package common.requests;

import java.io.Serializable;
import java.util.List;

public class ExecuteScriptRequest extends Request {

    private static final long serialVersionUID = 1L;

    private final String fileName;
    private final List<String> commands;

    public ExecuteScriptRequest(String fileName, List<String> commands) {
        super("execute_script");
        this.fileName = fileName;
        this.commands = commands;
    }

    public String getFileName() {
        return fileName;
    }

    public List<String> getCommands() {
        return commands;
    }
}