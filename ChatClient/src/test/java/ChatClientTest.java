import org.junit.jupiter.api.Test;

import java.util.concurrent.TimeUnit;

public class ChatClientTest {
    @Test
    public void StartChatClientTest() {
        // Запуск сервера
        ChatServer server = new ChatServerImpl(8080);
        server.start();

        // Запуск клиента1
        ChatClient client1 = new ChatClientImpl("test");
        client1.start();

        ChatClient client2 = new ChatClientImpl("retest");
        client2.start();
        try {
            TimeUnit.SECONDS.sleep(20);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
