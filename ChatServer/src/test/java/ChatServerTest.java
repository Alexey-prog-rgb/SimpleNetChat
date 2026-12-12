import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import java.io.*;
import java.net.Socket;
import java.sql.Date;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeUnit;


class ChatClientBuilder{
    private void build() {
        // лог
        Logger logger = new Logger("TestLog.txt", false);

        String nick = "test client0";

        // поток ввода
        String input = "test client" + 0 + "(" + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")) + ") > first message \n" +
                "test client" + 0 + "(" + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")) + ") > second message \n" +
                "test client" + 0 + "(" + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")) + ") > /exit \n";

        // Подключение к серверу
        try {
            Socket clientSocket = new Socket("localhost", 8080);
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                 PrintWriter writer = new PrintWriter(clientSocket.getOutputStream());
                 BufferedReader byteInputStream = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(input.getBytes())));
            ) {
                // отправка сообщений
                String line = "";
                while ((line = byteInputStream.readLine()) != null) {
                    writer.println(new ChatMessage(nick, line, "").toJson());
                    writer.flush();
                    logger.log(line);
                }

                // получение сообщений
                new Thread(() -> {
                    ObjectMapper mapper = new ObjectMapper();
                    while (true) {
                        try {
                            String message = reader.readLine();
                            logger.log(message);
                            if (message.contains("/exit")) {
                                break;
                            }
                        } catch (Exception e) {
                            break;
                        }
                    }
                }).start();
            } catch (Exception e) {
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
        }
    }
    public ChatClientBuilder() {
        this.build();
    }
}



public class ChatServerTest {
    @Test
    public void StartServerTest() {
        // запуск сервера
        ChatServer server = new ChatServerImpl();
        server.start();

        // запуск клиентов

        // act
        try {
            TimeUnit.SECONDS.sleep(5);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            server.shutdown();
        }
    }

    @Test
    public void ShutdownServerTest() {
        // Запуск сервера
        ChatServer server = new ChatServerImpl();
        server.start();

        // Запуск тестовых клиентов
        ChatClientBuilder clientBuilder = new ChatClientBuilder();

        // act
        try {
            TimeUnit.SECONDS.sleep(5);
            server.shutdown();
            TimeUnit.SECONDS.sleep(5);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

    }
}
