import java.io.*;
import java.util.Random;


import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class LoggerTest {
   @Test
   public void CreateLoggerTest() {
      // arrange
      Logger logger = new Logger("Log1.txt");
      // act
      boolean expected = true;
      File file = new File("Log1.txt");
      boolean actual = file.exists();
      // assert
      Assertions.assertEquals(expected, actual);
   }

   @Test
   public void LogTest() {
      // arrange
      Logger logger = new Logger("Log1.txt");
      // act
      Random random = new Random();
      String expected = "test" + random.nextInt(100_000);
      logger.log(expected);
      String s, actual = "";
      try(BufferedReader br = new BufferedReader(new FileReader("Log1.txt"))){
         while( (s = br.readLine()) != null){
            actual = s;
         }
      }catch(IOException e){
         System.out.println("Ошибка чтения из файла лога");
         Assertions.assertTrue(false);
      }

      // assert
      Assertions.assertTrue(expected.equals(actual));
   }

}
