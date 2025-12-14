package org.example.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.listener.StepExecutionListenerSupport;

public class LoggingStepListener extends StepExecutionListenerSupport {

    private static final Logger log = LoggerFactory.getLogger(LoggingStepListener.class);

    @Override
    public ExitStatus afterStep(StepExecution stepExecution) {
        log.info("Step '{}' finished with status={}, readCount={}, writeCount={}, commitCount={}, rollbackCount={}",
                stepExecution.getStepName(),
                stepExecution.getStatus(),
                stepExecution.getReadCount(),
                stepExecution.getWriteCount(),
                stepExecution.getCommitCount(),
                stepExecution.getRollbackCount());

        if (!stepExecution.getFailureExceptions().isEmpty()) {
            stepExecution.getFailureExceptions().forEach(ex -> log.error("Step failure: ", ex));
        }

        // return null to keep current ExitStatus
        return null;
    }
}
