
package com.contactmanagement.backend.user;

public final class UserExceptions {

    private UserExceptions() {
    }

    public static class UserNotFoundException extends RuntimeException {
        public UserNotFoundException(String message) {
            super(message);
        }
    }

    public static class IncorrectCurrentPasswordException
            extends RuntimeException {
        public IncorrectCurrentPasswordException(String message) {
            super(message);
        }
    }

    public static class SamePasswordException extends RuntimeException {
        public SamePasswordException(String message) {
            super(message);
        }
    }
}
