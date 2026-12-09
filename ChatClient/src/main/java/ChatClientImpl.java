import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.time.LocalTime;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public class ChatClientImpl implements ChatClient{
    private String nickname;
    private Thread chatThread;
    private static final Logger log = new Logger("ClientLog" + (new Random()).nextInt(100_000) + ".txt");
    private static final ObjectMapper mapper = new ObjectMapper();

    public ChatClientImpl(String nickname){
        this.nickname = nickname;
    }

    public void start(){
        log.log("Client->start: client started");
        // Подключение в серверу
        chatThread = new Thread(()->{
            try(
                    Socket socket = new Socket("localhost", 8080);
                    BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                    PrintWriter writer = new PrintWriter(socket.getOutputStream());
                ){
                log.log("Client->start: connected to server");

                // Отправка приветствия серверу
                TimeUnit.SECONDS.sleep(10);
                ChatMessage helloMessage = new ChatMessage(-1, nickname, "", LocalTime.now().toString());
                writer.write(helloMessage.toJson() + "\n");
                writer.flush();
                log.log("Client->start: send hello message<"+ helloMessage.toJson() +">");

                // Получение id от сервера - при получении id от сервера чат запущен
                try {
                    log.log("Client->start: before read id message");
                    String msg = reader.readLine();
                    ChatMessage idMessage = mapper.readValue(msg, ChatMessage.class);
                    log.log("Client->start: get id message<"+ idMessage.getId() +">");
                } catch (Exception e) {
                    log.log("Client->start: error read id message: " + e);
                    throw new RuntimeException(e);
                }

                // Запуск чата
                System.out.println(nickname + "> Chat started");

                // Отправка сообщения 2-му клиенту
                ExecutorService exec = Executors.newFixedThreadPool(1);
                Future<String> fout = exec.submit(new ClientOutCallable(writer));


                // Сообщение от 2-го клиента
                while(!fout.isDone()){
                    try{
                        String msg = reader.readLine();
                        ChatMessage message = mapper.readValue(msg, ChatMessage.class);
                        String charMessage = message.getNickname() + "> " + message.getMessage();
                        System.out.println(charMessage);
                    }catch(Exception e){

                    }
                }

            }catch(Exception e){
                log.log("Client->start: error create client socket: " + e);
            }
        });

        chatThread.start();
    }

    public void shutdown(){
        chatThread.interrupt();
        log.log("Client->shutdown: client shutdown");
    }
}
