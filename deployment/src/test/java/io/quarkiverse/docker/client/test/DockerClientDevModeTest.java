package io.quarkiverse.docker.client.test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.jboss.shrinkwrap.api.ShrinkWrap;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import io.quarkus.test.QuarkusDevModeTest;

public class DockerClientDevModeTest {

    @RegisterExtension
    static final QuarkusDevModeTest devModeTest = new QuarkusDevModeTest()
            .setArchiveProducer(() -> ShrinkWrap.create(JavaArchive.class).addClass(PingResource.class));

    private static String get() throws Exception {
        return HttpClient.newHttpClient().send(HttpRequest.newBuilder(URI.create("http://localhost:8080/ping")).build(),
                HttpResponse.BodyHandlers.ofString()).body();
    }

    /**
     * The client must keep working after a hot reload: the previous instance is closed on shutdown,
     * so the restarted application needs a fresh one (see issue #82).
     */
    @Test
    public void dockerClientWorksAfterHotReload() throws Exception {
        Assertions.assertEquals("OK", get());

        devModeTest.modifySourceFile("PingResource.java", s -> s.replace("\"OK\"", "\"OK-RELOADED\""));

        Assertions.assertEquals("OK-RELOADED", get());
    }
}
