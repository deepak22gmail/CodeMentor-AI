package com.codementor.docker;

import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.api.async.ResultCallback;
import com.github.dockerjava.api.command.CreateContainerResponse;
import com.github.dockerjava.api.command.ExecCreateCmdResponse;
import com.github.dockerjava.api.model.*;
import com.github.dockerjava.core.DefaultDockerClientConfig;
import com.github.dockerjava.core.DockerClientImpl;
import com.github.dockerjava.httpclient5.ApacheDockerHttpClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.*;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.Duration;
import java.util.concurrent.*;
import com.github.dockerjava.api.model.Statistics;
/**
 * Core Docker execution engine.
 *
 * Flow per execution:
 *  1. Write user code to a temp file on host
 *  2. Create a container with resource limits, bind-mount the temp dir
 *  3. For compiled languages: run compile step, check exit code
 *  4. Run the program, capture stdout + stderr via exec
 *  5. Force-remove the container and delete temp files
 *  6. Return ExecutionResult with output + stats
 */
@Slf4j
@Service
public class DockerExecutorService {

    @Value("${app.docker.memory-limit-mb:256}")
    private long memoryLimitMb;

    @Value("${app.docker.cpu-quota:50000}")
    private long cpuQuota;

    @Value("${app.docker.cpu-period:100000}")
    private long cpuPeriod;

    @Value("${app.docker.timeout-seconds:15}")
    private int timeoutSeconds;

    @Value("${app.docker.working-dir:/code}")
    private String workingDir;

    private final DockerClient dockerClient;

    public DockerExecutorService() {
        DefaultDockerClientConfig config = DefaultDockerClientConfig
            .createDefaultConfigBuilder()
            .withDockerHost("unix:///var/run/docker.sock")
            .build();

        ApacheDockerHttpClient httpClient = new ApacheDockerHttpClient.Builder()
            .dockerHost(URI.create("unix:///var/run/docker.sock"))
            .maxConnections(20)
            .connectionTimeout(Duration.ofSeconds(10))
            .responseTimeout(Duration.ofSeconds(60))
            .build();

        this.dockerClient = DockerClientImpl.getInstance(config, httpClient);
        log.info("DockerExecutorService initialized");
    }

    // ── Public API ────────────────────────────────────────────────────────

    public ExecutionResult execute(String code, String language) {
        LanguageImageMapper.LanguageConfig langConfig =
            LanguageImageMapper.getConfig(language);

        Path tempDir = null;
        String containerId = null;

        try {
            // 1. Write code to temp dir
            tempDir = createTempDirectory(code, langConfig);
            log.debug("Code written to: {}", tempDir);

            // 2. Pull image if not present
            ensureImageExists(langConfig.getDockerImage());

            // 3. Create container
            containerId = createContainer(langConfig, tempDir);
            dockerClient.startContainerCmd(containerId).exec();
            log.debug("Container started: {}", containerId);

            long startTime = System.currentTimeMillis();

            // 4. Compile if needed
            if (langConfig.isCompiled()) {
                ExecutionResult compileResult =
                    runCommand(containerId, langConfig.getCompileCommand(), 30);

                if (compileResult.getExitCode() != 0) {
                    log.debug("Compilation failed for language: {}", language);
                    return ExecutionResult.compilationFailure(compileResult.getStderr());
                }
            }

            // 5. Run the program
            ExecutionResult runResult =
                runCommand(containerId, langConfig.getRunCommand(), timeoutSeconds);

            long totalTime = System.currentTimeMillis() - startTime;

            // 6. Fetch container stats (memory/cpu)
            Statistics stats = getContainerStats(containerId);

            return ExecutionResult.builder()
                .stdout(runResult.getStdout())
                .stderr(runResult.getStderr())
                .exitCode(runResult.getExitCode())
                .executionTimeMs(totalTime)
                .memoryUsageKb(stats != null ? calculateMemoryKb(stats) : 0)
                .cpuUsagePercent(stats != null ? calculateCpuPercent(stats) : 0)
                .timedOut(runResult.isTimedOut())
                .compilationError(false)
                .build();

        } catch (Exception e) {
            log.error("Execution failed: {}", e.getMessage(), e);
            return ExecutionResult.builder()
                .stdout("")
                .stderr("Internal execution error: " + e.getMessage())
                .exitCode(-1)
                .timedOut(false)
                .compilationError(false)
                .executionTimeMs(0)
                .memoryUsageKb(0)
                .cpuUsagePercent(0)
                .build();

        } finally {
            // Always clean up — container + temp files
            cleanup(containerId, tempDir);
        }
    }

    // ── Private helpers ───────────────────────────────────────────────────

    private Path createTempDirectory(String code, LanguageImageMapper.LanguageConfig config)
        throws IOException {
        Path tempDir = Files.createTempDirectory("codementor_");
        Path codeFile = tempDir.resolve(config.getFileName());
        Files.writeString(codeFile, code, StandardCharsets.UTF_8);
        return tempDir;
    }

    private void ensureImageExists(String imageName) {
        try {
            dockerClient.inspectImageCmd(imageName).exec();
        } catch (Exception e) {
            log.info("Pulling Docker image: {}", imageName);
            try {
                dockerClient.pullImageCmd(imageName)
                    .exec(new ResultCallback.Adapter<>())
                    .awaitCompletion(5, TimeUnit.MINUTES);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Image pull interrupted: " + imageName);
            }
        }
    }

    private String createContainer(LanguageImageMapper.LanguageConfig config, Path tempDir) {
        // Resource limits
        HostConfig hostConfig = HostConfig.newHostConfig()
            .withMemory(memoryLimitMb * 1024 * 1024)          // bytes
            .withMemorySwap(memoryLimitMb * 1024 * 1024)       // disable swap
            .withCpuQuota(cpuQuota)
            .withCpuPeriod(cpuPeriod)
            .withNetworkMode("none")                            // no network
            .withReadonlyRootfs(false)
            .withBinds(new Bind(
                tempDir.toAbsolutePath().toString(),
                new Volume(workingDir)
            ))
            .withCapDrop(Capability.ALL)                        // drop all capabilities
            .withSecurityOpts(java.util.List.of("no-new-privileges"));

        CreateContainerResponse container = dockerClient
            .createContainerCmd(config.getDockerImage())
            .withHostConfig(hostConfig)
            .withWorkingDir(workingDir)
            .withTty(false)
            .withAttachStdout(true)
            .withAttachStderr(true)
            // Keep container alive waiting for exec commands
            .withCmd("sh", "-c", "sleep 60")
            .exec();

        return container.getId();
    }

    private ExecutionResult runCommand(String containerId, String[] command, int timeoutSec) {
        ExecCreateCmdResponse execCreate = dockerClient
            .execCreateCmd(containerId)
            .withCmd(command)
            .withAttachStdout(true)
            .withAttachStderr(true)
            .exec();

        ByteArrayOutputStream stdoutStream = new ByteArrayOutputStream();
        ByteArrayOutputStream stderrStream = new ByteArrayOutputStream();

        // Custom callback to separate stdout and stderr
        ResultCallback.Adapter<Frame> callback = new ResultCallback.Adapter<>() {
            @Override
            public void onNext(Frame frame) {
                if (frame.getStreamType() == StreamType.STDOUT) {
                    try {
                        stdoutStream.write(frame.getPayload());
                    } catch (IOException ignored) {}
                } else if (frame.getStreamType() == StreamType.STDERR) {
                    try {
                        stderrStream.write(frame.getPayload());
                    } catch (IOException ignored) {}
                }
            }
        };

        boolean timedOut = false;
        try {
            dockerClient.execStartCmd(execCreate.getId())
                .exec(callback)
                .awaitCompletion(timeoutSec, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            timedOut = true;
        }

        // Get exit code
        Long exitCodeLong = dockerClient
            .inspectExecCmd(execCreate.getId())
            .exec()
            .getExitCodeLong();
        int exitCode = (exitCodeLong != null) ? exitCodeLong.intValue() : -1;

        if (timedOut) {
            return ExecutionResult.timeout();
        }

        return ExecutionResult.builder()
            .stdout(stdoutStream.toString(StandardCharsets.UTF_8))
            .stderr(stderrStream.toString(StandardCharsets.UTF_8))
            .exitCode(exitCode)
            .timedOut(false)
            .compilationError(false)
            .executionTimeMs(0) // set by caller
            .memoryUsageKb(0)
            .cpuUsagePercent(0)
            .build();
    }

    private Statistics getContainerStats(String containerId) {
        try {
            final Statistics[] statsHolder = new Statistics[1];
            CountDownLatch latch = new CountDownLatch(1);

            dockerClient.statsCmd(containerId)
                .withNoStream(true)
                .exec(new ResultCallback.Adapter<>() {
                    @Override
                    public void onNext(Statistics stats) {
                        statsHolder[0] = stats;
                        latch.countDown();
                    }
                });

            latch.await(3, TimeUnit.SECONDS);
            return statsHolder[0];
        } catch (Exception e) {
            log.warn("Could not fetch container stats: {}", e.getMessage());
            return null;
        }
    }

    private long calculateMemoryKb(Statistics stats) {
        try {
            if (stats == null || stats.getMemoryStats() == null) {
                return 0;
            }

            Long usage = stats.getMemoryStats().getUsage();

            if (usage == null) {
                return 0;
            }

            return usage / 1024;
        } catch (Exception e) {
            return 0;
        }
    }


    private double calculateCpuPercent(Statistics stats) {
        try {

            if (stats == null ||
                    stats.getCpuStats() == null ||
                    stats.getPreCpuStats() == null) {
                return 0.0;
            }

            long cpuDelta =
                    stats.getCpuStats().getCpuUsage().getTotalUsage()
                            - stats.getPreCpuStats().getCpuUsage().getTotalUsage();

            long systemDelta =
                    stats.getCpuStats().getSystemCpuUsage()
                            - stats.getPreCpuStats().getSystemCpuUsage();

            Long onlineCpus = stats.getCpuStats().getOnlineCpus();

            if (systemDelta > 0 && onlineCpus != null) {
                return ((double) cpuDelta / systemDelta)
                        * onlineCpus * 100.0;
            }

        } catch (Exception e) {
            log.warn("CPU calc failed: {}", e.getMessage());
        }

        return 0.0;
    }




    private void cleanup(String containerId, Path tempDir) {
        if (containerId != null) {
            try {
                dockerClient.stopContainerCmd(containerId)
                    .withTimeout(2).exec();
            } catch (Exception ignored) {}
            try {
                dockerClient.removeContainerCmd(containerId)
                    .withForce(true).exec();
                log.debug("Container removed: {}", containerId);
            } catch (Exception e) {
                log.warn("Failed to remove container {}: {}", containerId, e.getMessage());
            }
        }
        if (tempDir != null) {
            try {
                deleteDirectory(tempDir);
            } catch (IOException e) {
                log.warn("Failed to delete temp dir: {}", e.getMessage());
            }
        }
    }

    private void deleteDirectory(Path path) throws IOException {
        if (Files.exists(path)) {
            Files.walk(path)
                .sorted(java.util.Comparator.reverseOrder())
                .forEach(p -> {
                    try { Files.delete(p); }
                    catch (IOException ignored) {}
                });
        }
    }
}
