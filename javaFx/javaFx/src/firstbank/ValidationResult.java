package firstbank;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ValidationResult {
    private final Map<String, String> fieldErrors = new LinkedHashMap<>();
    private AccountApplication application;

    public void addError(String field, String message) {
        fieldErrors.put(field, message);
    }

    public boolean isValid() {
        return fieldErrors.isEmpty();
    }

    public Map<String, String> getFieldErrors() {
        return Collections.unmodifiableMap(fieldErrors);
    }

    public List<String> getMessages() {
        return new ArrayList<>(fieldErrors.values());
    }

    public AccountApplication getApplication() {
        return application;
    }

    public void setApplication(AccountApplication application) {
        this.application = application;
    }
}
