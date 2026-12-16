package io.quarkiverse.docker.client.test;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;

import com.github.dockerjava.api.DockerClient;

@Path("/ping")
public class PingResource {
    @Inject
    DockerClient client;

    @GET
    public String ping() {
        try {
            client.pingCmd().exec();
            return "OK";
        } catch (Exception e) {
            return "ERR " + e;
        }
    }
}
