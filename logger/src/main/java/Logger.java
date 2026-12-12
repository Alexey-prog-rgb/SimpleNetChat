import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

// Логиование сообщений между клиентом и сервером
// Если файл лога не существует, то он будет создан в противном случае файл
// открывается для добавления сообщений
public class Logger {
    private String logFileName;
    private boolean useConsole = true;


    public Logger(String logFileName) {
        this.logFileName = logFileName;

    }

    public Logger(String logFileName, boolean useConsole) {
        this.logFileName = logFileName;
        this.useConsole = useConsole;
    }

    public void log(String message) {
        File file = new File(logFileName);
        boolean isExist = file.exists();
        try(FileWriter writer = new FileWriter(logFileName, isExist)){
            writer.append(message + "\n");
            writer.flush();
            if(useConsole){
                System.out.println(message);
            }
        }catch(IOException ex){
            System.out.println(ex);
        }
    }
}
