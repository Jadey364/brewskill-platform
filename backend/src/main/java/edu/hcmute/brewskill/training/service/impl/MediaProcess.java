package edu.hcmute.brewskill.training.service.impl;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

final class MediaProcess {
    private static final Logger LOG = LoggerFactory.getLogger(MediaProcess.class);

    private MediaProcess() {}

    static void run(
            Path directory,
            Runnable heartbeat,
            Duration timeout,
            Path metrics,
            String step,
            String... arguments)
            throws IOException, InterruptedException {
        heartbeat.run();
        var builder =
                new ProcessBuilder(arguments)
                        .directory(directory.toFile())
                        .redirectErrorStream(true)
                        .redirectOutput(
                                metrics == null
                                        ? ProcessBuilder.Redirect.DISCARD
                                        : ProcessBuilder.Redirect.to(metrics.toFile()));
        builder.environment().remove("LEARNING_AI_API_KEY");
        long start = System.nanoTime();
        Process process;
        try {
            process = builder.start();
        } catch (IOException failure) {
            LOG.warn("learning_media_process step={} outcome=START_FAILED", step);
            throw new IOException(step + " could not start.", failure);
        }
        try {
            long remaining = timeout.toNanos();
            while (remaining > 0
                    && !process.waitFor(
                            Math.min(remaining, TimeUnit.SECONDS.toNanos(5)),
                            TimeUnit.NANOSECONDS)) {
                remaining = timeout.toNanos() - (System.nanoTime() - start);
                if (remaining > 0) heartbeat.run();
            }
            if (process.isAlive()) {
                LOG.warn("learning_media_process step={} outcome=TIMEOUT", step);
                throw new IOException(step + " timed out.");
            }
            if (process.exitValue() != 0) {
                LOG.warn(
                        "learning_media_process step={} outcome=FAILED exit_code={}",
                        step,
                        process.exitValue());
                throw new IOException(step + " did not finish successfully.");
            }
        } finally {
            if (process.isAlive()) {
                process.descendants().forEach(ProcessHandle::destroyForcibly);
                process.destroyForcibly();
                process.waitFor(2, TimeUnit.SECONDS);
            }
        }
    }
}
