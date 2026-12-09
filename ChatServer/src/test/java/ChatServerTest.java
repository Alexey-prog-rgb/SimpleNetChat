import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.time.LocalTime;
import java.util.concurrent.TimeUnit;

// Тест сервера - класс для запуска 10 тестовых клиентов
class TestClientBuilder {
    public TestClientBuilder() {
        for(int i = 0; i < 2; i++){
            String nick = "test" + i;
            new Thread(() -> {
                System.out.println("Run test client: " + nick);
                try(Socket clientSocket = new Socket("localhost", 8080)){
                    try(BufferedReader reader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                        OutputStreamWriter writer = new OutputStreamWriter(clientSocket.getOutputStream())
                    ){
                        System.out.println("\t<" + nick + "> get input/output stream");
                        // Приветствие
                        ChatMessage msg = new ChatMessage(-1, nick, "", LocalTime.now().toString());
                        System.out.println("\t<" + nick + "> build hello-message: " + msg.toJson());
                        writer.write(msg.toJson() + "\n");
                        writer.flush();
                        System.out.println("\t\t<" + nick + "> send hello-message to server ");

                        // Получение id
                        String idMessaage = reader.readLine();
                        if(idMessaage == null){
                            idMessaage = "{\"id\":\"-1\",\"nickname\":\"\",\"message\":\"\",\"time\":\"\"}";
                        }
                        System.out.println("\t\t<" + nick + "> get id-message from server: " + idMessaage);
                        ObjectMapper mapper = new ObjectMapper();
                        System.out.println("\t\t<" + nick + "> get mapper");
                        ChatMessage x = mapper.readValue(idMessaage, ChatMessage.class);
                        long id = -100;
                        if(x != null){
                            id = x.getId();
                        }
                        System.out.printf("Test client(%s) get id = <%d> from server\n", nick, id);

                        // Какие-то сообщения

                        // Пауза на 10 секунд
                        TimeUnit.SECONDS.sleep(10);

                        // Завершение чата
                        msg = new ChatMessage(id, nick, "end", "");
                        writer.write(msg.toJson() + "\n");
                        writer.flush();
                        System.out.println("\t\t<" + nick + "> send end-message to server : " + msg.toJson());
                    }catch (Exception e){
                        System.out.println("Error start test client - get input/output stream!");
                    }

                } catch (Exception e) {
                    System.out.println("Error start test client - create socket!");
                }
            }).start();
        }
    }
}
;

public class ChatServerTest {
    @Test
    public void StartServerTest() {
        // arrange
        ChatServer server = new ChatServerImpl(8080);
        server.start();
        // act
        // Запуск тестовых клиентов
        try {
            TimeUnit.SECONDS.sleep(3);
        }catch (Exception e){}
        new TestClientBuilder();

        // Ожидание завершения работы
        try {
            TimeUnit.SECONDS.sleep(30);
        }catch (Exception e){}
    }

    @Test
    public void ShutdownServerTest() {
        // arrange
        ChatServer server = new ChatServerImpl(8080);
        server.start();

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
