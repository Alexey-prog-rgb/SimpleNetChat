import tools.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.LocalTime;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

public class ChatServerImpl implements ChatServer {
    private int port;
    private ServerSocket serverSocket;
    private boolean isRunning;

    // Лог сервера
    private static final Logger log = new Logger("ServerLog.txt");

    // Передача лога для логирования чатов - начало и конец чата для пользователей с их id.
    public static Logger getLog(){ return log; }

    // ObjectMapper для парсинга сообщений от клиента.
    private static final ObjectMapper mapper = new ObjectMapper();
    public static ObjectMapper getMapper(){ return mapper; }

    // Список клиентов для организации чатов сервером. Обрабатывается своим потоком.
    private final Map<Long, Socket> clients = Collections.synchronizedMap(new HashMap<>());

    // Счетчик id для клиентов.
    private static final AtomicLong userIdCounter = new AtomicLong(0);

    // Добавление нового клиента в список. Перед добавлением проверяет, приветственное сообщение от клиента.
    private synchronized void addClient(Socket client) {
        if(client == null){
            return;
        }

        log.log("Server, addClient call for " + client + "\n");
        // Ожидание сообщения от клиента.
        try(BufferedReader reader = new BufferedReader(new InputStreamReader(client.getInputStream()));
            OutputStreamWriter writer = new OutputStreamWriter(client.getOutputStream())){
            // Сообщение от клиента в формате JSON.
            String message = reader.readLine();
            log.log("Server, addClient read message: " + message + "\n");

            // Парсинг сообщения.
            ChatMessage msg = mapper.readValue(message, ChatMessage.class);

            // Проверка на приветствие - id == -1
            if(msg.getId() != -1){
                log.log("Error: client sent not hello-message (id != -1): " + msg.getId() + "\n");
                client.close();
                return;
            }
            log.log("Server, addClient: this messae is hello-message\n");

            // Отправка id клиенту.
            ChatMessage answer = new ChatMessage(userIdCounter.getAndIncrement(), "", "", LocalTime.now().toString());
            writer.write(answer.toJson() + "\n");
            writer.flush();
            log.log("Server, addClient: send id to client: " + answer.getId() + "\n");
        }catch(IOException e){
            log.log("Error reading from client hello-message: " + e + "\n");
            return;
        }


        // Добавление клиента в список.
        synchronized (clients){
            clients.put(userIdCounter.get(), client);
        }

    }

    // Чаты клиентов.
    private final ExecutorService chats = Executors.newCachedThreadPool();

    // Поток разбирает список клиентов 'clients'.
    // При наличии более 2-х клиентов извлекает их из списка и запускает чат между клиентами.
    // Разбор списка запускается каждые 2 секунды.
    private final Thread chatBuilderThead = new Thread(() -> {
        log.log("Chat builder thread started!\n");
        while(!Thread.currentThread().isInterrupted()){
            try{
                TimeUnit.SECONDS.sleep(2);
            }catch (InterruptedException e){
                log.log("Error in chart builder tread (sleet 2 sec): " + e + "\n");

            }

            // Проверка на подключение более 2-х клиентов.
            synchronized (clients){
                log.log("Chat builder thread wait clients. Total clients: " + clients.size());
                if(clients.size() >= 2){
                    Random r = new Random();
                    try{
                        // 1-й клиент.
                        List<Long> keysList = clients.keySet().stream().toList();
                        int i1 = r.nextInt(keysList.size());
                        int i2 = r.nextInt(keysList.size());
                            while(i1 == i2){
                                i2 = r.nextInt(keysList.size());
                            }
                        Socket client1 = clients.remove(keysList.get(i1));
                        // 2-й клиент.
                        Socket client2 = clients.remove(keysList.get(i2));
                        log.log("Chat builder thread get clients for chat: " + client1 + " and " + client2 + "\n");

                         // Запуск чата между клиентами.
                        chats.execute(new UserChat(client1, client2));
                    }catch (Exception e){
                        log.log("Error in chart builder tread (get clients for chat): " + e + "\n");
                    }


                }
            }
        }
        log.log("Chat builder thread stopped!\n");
    });


    // Запуск сервера.
    public void start() {
        isRunning = true;
        new Thread(() -> {
            try {
                serverSocket = new ServerSocket(port);
                log.log("Server started on port " + port);

                // Запуск потока для разбора списка клиентов.
                chatBuilderThead.start();

                while(isRunning){
                    Socket clientSocket = serverSocket.accept();
                    log.log("Server accepted client: " + clientSocket);
                    addClient(clientSocket);
                }
                log.log("End server work!");
            }catch (IOException e){
                log.log("Error creating server socket: " + e);
            }
        }).start();
    }

    // Остановка сервера.
    public void shutdown() {
        // Остановка чатов.
        chats.shutdown();

        // Остановка потока разбора списка клиентов.
        chatBuilderThead.interrupt();

        isRunning = false;
    }



    public ChatServerImpl(int port){
        this.port = port;
    }
}
