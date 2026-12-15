package io.quarkiverse.docker.client.runtime;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

import com.github.dockerjava.api.DockerClient;

import io.quarkiverse.docker.client.runtime.config.DockerClientRuntimeConfig;
import io.quarkiverse.docker.client.runtime.config.DockerRuntimeConfig;
import io.quarkus.runtime.annotations.Recorder;

/**
 * Runtime recorder for Docker client initialization and management.
 * This recorder is responsible for creating and managing Docker client instances
 * during the Quarkus application startup phase.
 *
 * <p>
 * The recorder handles:
 * </p>
 * <ul>
 * <li>Initialization of both default and named Docker clients</li>
 * <li>Client configuration management</li>
 * <li>Bean creation for dependency injection</li>
 * </ul>
 *
 * <p>
 * Example configuration in application.properties:
 * </p>
 *
 * <pre>
 * # Default client
 * quarkus.docker.docker-host=tcp://localhost:2375
 *
 * # Named client
 * quarkus.docker."production".docker-host=tcp://prod-host:2375
 * quarkus.docker."production".enabled=true
 * </pre>
 *
 * @see DockerClient
 * @see DockerClientFactory
 * @see DockerRuntimeConfig
 */
@Recorder
public class DockerClientRecorder {

    private final DockerRuntimeConfig config;

    public DockerClientRecorder(DockerRuntimeConfig config) {
        this.config = config;
    }

    /**
     * Validates that a configuration exists for each of the given client names.
     * This method is called during application startup. The clients themselves are created
     * by the bean suppliers, so that every application start (including dev mode reloads)
     * gets fresh instances instead of ones already closed by the previous shutdown.
     *
     * @param names Set of client names to validate
     * @throws IllegalStateException if configuration is missing for any client
     * @throws IllegalArgumentException if names is null
     */
    public void initialize(Set<String> names) {
        if (names == null) {
            throw new IllegalArgumentException("Client names set cannot be null");
        }

        for (String name : names) {
            if (getConfigForName(config, name).isEmpty()) {
                throw new IllegalStateException(
                        String.format("No configuration found for Docker client: %s", name));
            }
        }
    }

    /**
     * Retrieves the configuration for a given client name.
     * Handles both default and named client configurations.
     *
     * @param cfg The Docker runtime configuration
     * @param name The client name
     * @return Optional containing the client configuration if found
     */
    static Optional<DockerClientRuntimeConfig> getConfigForName(DockerRuntimeConfig cfg, String name) {
        if (DockerRuntimeConfig.isDefaultClient(name)) {
            return Optional.ofNullable(cfg.defaultDockerClient());
        }

        return cfg.namedDockerClients().entrySet().stream()
                .filter(entry -> entry.getKey().equalsIgnoreCase(name))
                .map(Map.Entry::getValue)
                .findFirst();
    }

    /**
     * Creates a supplier for the default Docker client bean.
     * This supplier is used by the CDI container for dependency injection.
     *
     * @return Supplier that creates the default Docker client instance
     */
    public Supplier<DockerClient> createDockerClientBean() {
        return () -> createClient(DockerRuntimeConfig.DEFAULT_CLIENT_NAME, "Default Docker client not initialized");
    }

    /**
     * Creates a supplier for a named Docker client bean.
     * This supplier is used by the CDI container for dependency injection
     * of named clients.
     *
     * @param clientName The name of the client to create a supplier for
     * @return Supplier that creates the named Docker client instance
     */
    public Supplier<DockerClient> createNamedDockerClientBean(String clientName) {
        return () -> createClient(clientName, String.format("Docker client '%s' not initialized", clientName));
    }

    /**
     * Creates a new Docker client for the given name. The bean is a singleton, so this runs once
     * per application lifecycle and the instance is closed by the bean destroyer on shutdown.
     *
     * @param name The client name
     * @param notInitializedMessage Error message used when the client is missing or disabled
     * @return A new DockerClient instance
     * @throws IllegalStateException if the client is not configured or not enabled
     */
    private DockerClient createClient(String name, String notInitializedMessage) {
        DockerClientRuntimeConfig clientConfig = getConfigForName(config, name)
                .filter(DockerClientRuntimeConfig::enabled)
                .orElseThrow(() -> new IllegalStateException(notInitializedMessage));
        return new DockerClientFactory(clientConfig).createClient();
    }
}
