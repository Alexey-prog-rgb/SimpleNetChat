import tools.jackson.databind.ObjectMapper;

import java.io.*;
import java.net.Socket;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Properties;
import java.util.Random;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class ChatClientImpl implements ChatClient{
    // Свойства клиента
    private static final String PROPERTIES_FILE = "client.properties";
    private static final String PORT_ID = "SERVER_PORT";
    private Integer port = 8080;
    private final Properties prop = new Properties();

    private String nickname;

    private Thread chatThread;
    private ExecutorService exec = Executors.newFixedThreadPool(1);

    private static final Logger dbgLog = new Logger("ClientLog" + (new Random()).nextInt(100_000) + ".txt", false);
    private static final Logger msgLog = new Logger("ClientMsgLog.txt", false);


    private static final ObjectMapper mapper = new ObjectMapper();

    public static Logger getDbgLog(){
        return dbgLog;
    }

    private static final Object monitor = new Object();

    public ChatClientImpl(){
        try {
            prop.load(new FileReader(PROPERTIES_FILE));
            port = Integer.parseInt(prop.getProperty(PORT_ID));
        } catch (IOException e) {
            dbgLog.log("Client->ChatClientImpl: error load properties: " + e + " (use default port 8080)");
            port = 8080;
        }finally{
            dbgLog.log("Client->ChatClientImpl: port = " + port);
        }
    }

    public void start(){
        dbgLog.log("Client->start: client started");

        // Ввов ника
        System.out.println("Enter nickname: " );
        Scanner scan = new Scanner(System.in);
        nickname = scan.nextLine();
        dbgLog.log("Client->start: entered nickname = " + nickname);

        // Подключение в серверу
        chatThread = new Thread(()->{
            try(
                    Socket socket = new Socket("localhost", port);
                    BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                    PrintWriter writer = new PrintWriter(socket.getOutputStream());
                ){
                dbgLog.log("Client->start: connected to server");

                // Запуск чата
                System.out.println(nickname + "> Chat started");

                // Получение сообщений из чата
                Future<?> serverMsg = null;
                try {
                    serverMsg = exec.submit(new ServerMessageCallable(reader, monitor));
                } catch (Exception e) {
                    dbgLog.log("Client->start: error start server message thread reader: " + e);
                    return;
                }
                dbgLog.log("Client->start: start server message thread reader");

                // Отправка сообщений в чат
                boolean isClientExit = false;
                while(!chatThread.isInterrupted()){
                    try {
                        // Начало строки сообщения
                        String msgTime = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
                        String msgPrefix = nickname + "(" + msgTime  + ") > ";
                        System.out.print(msgPrefix);

                        // Считывание сообщения пользователя
                        String msg;
                        synchronized (monitor) {
                            dbgLog.log("Client->start: before client input");
                            msg = msgPrefix + scan.nextLine();
                            msgLog.log(msg);
                            dbgLog.log("Client->start: entered message = " + msg);
                            // Выход из чата
                            if(msg.contains("/exit")){
                                dbgLog.log("Client->start: exit from chat by exit-message = " + msg);
                                serverMsg.cancel(true);
                                isClientExit = true;
                            }
                        }

                        // Отправка сообщения на сервер
                        ChatMessage chatMessage= new ChatMessage(nickname, msg, msgTime);
                        writer.write(chatMessage.toJson() + "\n");
                        writer.flush();
                        dbgLog.log("Client->start: sent message to server = " + chatMessage.toJson());
                        if(isClientExit){
                            break;
                        }
                    } catch (Exception e) {
                        dbgLog.log("Client->start: error read client input: " + e);
                    }
                }
                dbgLog.log("Client->start: exit from chat");

                // Закрытие потока отправки сообщений на сервер
                exec.shutdownNow();
            }catch(Exception e){
                dbgLog.log("Client->start: error create client socket: " + e);
            }
        });

        chatThread.start();
    }

    public void shutdown(){
        dbgLog.log("Client->shutdown: start shutdown");
        exec.shutdownNow();
        chatThread.interrupt();
        dbgLog.log("Client->shutdown: end shutdown");
    }
}
