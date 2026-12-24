package bg.tues.schoolhub.model;

import bg.tues.schoolhub.exception.InvalidDataException;

final class TextValidator {

    private TextValidator() {
    }

    static String requireText(String text, String fieldName) {
        if (text == null || text.isBlank()) {
            throw new InvalidDataException("Полето „" + fieldName + "“ е задължително.");
        }
        return text.strip();
    }
}
