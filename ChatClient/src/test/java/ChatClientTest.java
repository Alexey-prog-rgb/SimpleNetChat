import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.TimeUnit;

public class ChatClientTest {
    @Test
    public void StartChatClientTest() {
        // Запуск сервера
        ChatServer server = new ChatServerImpl();
        server.start();

        // Имитация ввода данных в консоль
        InputStream systemIn = System.in;
        String input = "TestClient\n" + /* ник*/
                "TestClient(15:30:00)> First message\n" + /*сообщение 1*/
                "TestClient(15:31:00)> Second message\n" + /*сообщение 2*/
                "TestClient(15:32:00)> /exit\n"; /*выход */
        ChatClient client = null;
        try{
            System.setIn(new ByteArrayInputStream(input.getBytes()));
            // Вывод предполагаемого ввода в консоль
            System.out.println("Test input:");
            System.out.println(input);

            // Запуск клиента
            client = new ChatClientImpl();
            client.start();
        }catch (Exception e){
            System.out.println("Test exception: " + e);
        }
        finally{
            System.setIn(systemIn);
        }

        try {
            TimeUnit.SECONDS.sleep(10);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        if(client != null) client.shutdown();
    }
}
