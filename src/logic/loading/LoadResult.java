package logic.loading;

    public class LoadResult {
        private final boolean success;
        private final String message;

        public LoadResult(boolean success, String message) {
            this.success = success;
            this.message = message;
        }

        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }

        @Override
        public String toString() {
            return "LoadResult{success=" + success + ", message='" + message + "'}";
        }
    }

