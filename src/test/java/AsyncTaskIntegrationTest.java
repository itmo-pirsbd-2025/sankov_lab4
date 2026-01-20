import org.example.async.client.ClientApp;
import org.example.async.service.AsyncTaskServiceImpl;
import org.junit.jupiter.api.*;
import io.grpc.Server;
import io.grpc.netty.shaded.io.grpc.netty.NettyServerBuilder;

import static org.junit.jupiter.api.Assertions.*;

public class AsyncTaskIntegrationTest {  // простое имя

    Server testServer;
    ClientApp testClient;
    int testPort = 0;

    @BeforeEach
    public void before() throws Exception {
        testPort = 50052;
        testServer = NettyServerBuilder.forPort(testPort)
                .addService(new AsyncTaskServiceImpl())
                .build().start();

        System.out.println("=== test server на " + testPort + " ===");
        testClient = new ClientApp("localhost", testPort);
    }

    @AfterEach
    public void after() throws Exception {
        if (testClient != null) testClient.shutdown();
        if (testServer != null) testServer.shutdownNow();
        System.out.println("test server stopped");
    }

    @Test
    public void testSubmit() {
        var handle = testClient.submitTask("test data");
        System.out.println("handle: " + handle.getTaskId());

        assertNotNull(handle.getTaskId());
        assertFalse(handle.getTaskId().isEmpty());
    }

    @Test
    public void testFullFlow() throws InterruptedException {
        var handle = testClient.submitTask("hello server");
        System.out.println("отправили задачу: " + handle.getTaskId());

        var result = testClient.awaitResult(handle);

        assertNotNull(result);
        assertNotNull(result.getResult());
        System.out.println("результат: " + result.getResult());
    }
}
