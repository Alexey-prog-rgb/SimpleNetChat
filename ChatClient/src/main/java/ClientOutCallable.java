import java.io.PrintWriter;
import java.util.Scanner;
import java.util.concurrent.Callable;

public class ClientOutCallable implements Callable {
    private PrintWriter out;

    public ClientOutCallable(PrintWriter out) {
        this.out = out;
    }


    public String call()  {
        Scanner scanner = new Scanner(System.in);
        while (true) {
            String s = scanner.nextLine();
            out.write(s + "\n");
            out.flush();
            if (s.equals("end")) break;
        }

        return "";
    }
}
