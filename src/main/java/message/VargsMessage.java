package message;

import java.util.ArrayList;
import java.util.Arrays;

public class VargsMessage {
    private final String methodName;
    private final String className;
    private final ArrayList<Object> fields = new ArrayList<>();

    public VargsMessage(String className, String methodName, Object... fields) {
        this.methodName = methodName;
        this.className = className;
        this.fields.addAll(Arrays.asList(fields));
    }

    public String getMethodName() {
        return methodName;
    }

    public String getClassName() {
        return className;
    }

    public ArrayList<Object> getFields() {
        return fields;
    }
}