package br.edu.uemg.ideariomobile.model;

public class OperationResult<T> {

    private final boolean success;
    private final T data;
    private final String userMessage;

    private OperationResult(boolean success, T data, String userMessage) {
        this.success = success;
        this.data = data;
        this.userMessage = userMessage;
    }

    public static <T> OperationResult<T> ok(T data) {
        return new OperationResult<>(true, data, null);
    }

    public static <T> OperationResult<T> error(String userMessage) {
        return new OperationResult<>(false, null, userMessage);
    }

    public boolean isSuccess() {
        return success;
    }

    public T getData() {
        return data;
    }

    public String getUserMessage() {
        return userMessage;
    }
}