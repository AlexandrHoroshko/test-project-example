package com.solidgate.utils;

import java.lang.reflect.InvocationTargetException;
import org.testng.IRetryAnalyzer;

import org.testng.ITestResult;

import lombok.extern.slf4j.Slf4j;

/**
 * TestNG interceptor that runs failed tests twice to handle flaky test
 * scenarios.
 * Only retries tests that are failed not with assertion exception.
 */
@Slf4j
public class RunTwiceOnFailureInterceptor implements IRetryAnalyzer {

    private int retryCount = 0;
    private static final int MAX_RETRY_COUNT = 1;

    @Override
    public boolean retry(ITestResult res) {
        if (res.getThrowable() != null && !isAssertionException(res.getThrowable()) && retryCount < MAX_RETRY_COUNT) {
            retryCount++;
            log.info("Test failed but marked for retry with non-assertion exception. Retrying: {} (attempt: {} of {})",
                    res.getName(), retryCount, MAX_RETRY_COUNT);
            return true;
        } else if (res.getThrowable() != null) {
            log.info("Test failed but not eligible for retry: {}", res.getName());
        }
        return false;
    }

    private boolean isAssertionException(Throwable throwable) {
        if (throwable == null) {
            return false;
        }

        String className = throwable.getClass().getName();

        // Check direct assertion exceptions
        if (className.contains("AssertionError") ||
                className.contains("org.testng.Assert") ||
                throwable instanceof AssertionError ||
                (className.contains("org.junit") && className.contains("Assert"))) {
            return true;
        }

        // Special case: TestNG wraps assertions in InvocationTargetException
        // Check the immediate cause for these wrappers
        if (throwable instanceof InvocationTargetException) {
            Throwable cause = throwable.getCause();
            if (cause != null) {
                String causeClassName = cause.getClass().getName();
                return causeClassName.contains("AssertionError") ||
                        causeClassName.contains("org.testng.Assert") ||
                        cause instanceof AssertionError ||
                        (causeClassName.contains("org.junit") && causeClassName.contains("Assert"));
            }
        }

        return false;
    }
}
