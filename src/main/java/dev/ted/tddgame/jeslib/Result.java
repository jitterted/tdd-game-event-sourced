package dev.ted.tddgame.jeslib;

public sealed abstract class Result<SUCCESS, FAILURE> {

    public static <SUCCESS, FAILURE> Result<SUCCESS, FAILURE> success(SUCCESS value) {
        return new SuccessResult<>(value);
    }

    public static <SUCCESS, FAILURE> Result<SUCCESS, FAILURE> failure(FAILURE message) {
        return new FailureResult<>(message);
    }

    public abstract SUCCESS successValue();

    public abstract boolean isSuccess();

    public boolean isFailure() {
        return !isSuccess();
    }

    public abstract FAILURE failureInfo();


    private static final class SuccessResult<SUCCESS, FAILURE> extends Result<SUCCESS, FAILURE> {
        private final SUCCESS value;

        private SuccessResult(SUCCESS value) {
            this.value = value;
        }

        @Override
        public boolean isSuccess() {
            return true;
        }

        @Override
        public SUCCESS successValue() {
            return value;
        }

        @Override
        public FAILURE failureInfo() {
            throw new IllegalStateException("Success result has no failure info");
        }
    }

    private static final class FailureResult<SUCCESS, FAILURE> extends Result<SUCCESS, FAILURE> {
        private final FAILURE failureInfo;

        private FailureResult(FAILURE failureInfo) {
            this.failureInfo = failureInfo;
        }

        @Override
        public boolean isSuccess() {
            return false;
        }

        @Override
        public SUCCESS successValue() {
            throw new IllegalStateException("Failure result has no success value");
        }

        @Override
        public FAILURE failureInfo() {
            return failureInfo;
        }
    }

}
