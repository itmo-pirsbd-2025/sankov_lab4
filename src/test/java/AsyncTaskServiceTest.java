import org.example.async.*;
import org.example.async.client.ClientApp;
import org.example.async.service.AsyncTaskServiceImpl;
import org.junit.jupiter.api.*;
import io.grpc.stub.StreamObserver;

import static org.junit.jupiter.api.Assertions.*;

public class AsyncTaskServiceTest {

    AsyncTaskServiceImpl srv;
    ClientApp client;

    @BeforeEach
    void init() {
        srv = new AsyncTaskServiceImpl();
        client = null;
    }

    @Test
    void testSubmitOk() {
        TaskRequest req = TaskRequest.newBuilder()
                .setPayload("test")
                .build();

        Object[] result = {null};

        srv.submit(req, new StreamObserver<TaskHandle>() {
            public void onNext(TaskHandle h) {
                result[0] = h;
            }
            public void onError(Throwable t) {
                fail("submit error: " + t);
            }
            public void onCompleted() { }
        });
        TaskHandle handle = (TaskHandle) result[0];
        assertNotNull(handle);
        assertNotNull(handle.getTaskId());
        System.out.println("сгенерировал ID: " + handle.getTaskId());
    }


    @Test
    void testUnknownTask() {
        TaskHandle fake = TaskHandle.newBuilder()
                .setTaskId("fake123")
                .build();

        Object[] error = {null};

        srv.awaitResult(fake, new StreamObserver<TaskResult>() {
            public void onNext(TaskResult r) { }
            public void onError(Throwable t) {
                error[0] = t;
            }
            public void onCompleted() { }
        });

        assertNotNull(error[0]);
        assertTrue(error[0] instanceof IllegalArgumentException);
    }
    @Test
    @Disabled("запустить когда сервер на 50051")
    void clientTest() {
        ClientApp c = new ClientApp("localhost", 50051);

        var handle = c.submitTask("hello");
        System.out.println("task id: " + handle.getTaskId());

        var result = c.awaitResult(handle);
        System.out.println("result: " + result.getResult());

        assertNotNull(result.getResult());
        c.shutdown();
    }
}
