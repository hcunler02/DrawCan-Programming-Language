package src;
import javax.swing.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Kullanim: java src.Main examples/cicek.dc");
            return;
        }
        String dosyaYolu = args[0];
        try {
            String icerik = new String(Files.readAllBytes(Paths.get(dosyaYolu)));
            JFrame frame = new JFrame("DrawCan Interpreter - " + dosyaYolu);
            TurtleCanvas canvas = new TurtleCanvas(800, 600);
            frame.add(canvas);
            frame.pack();
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            new Thread(() -> {
                try {
                    Lexer lexer = new Lexer(icerik);
                    List<Token> tokens = lexer.scanTokens();
                    
                    Parser parser = new Parser(tokens);
                    List<Stmt> statements = parser.parse();
                    
                    Interpreter interpreter = new Interpreter(canvas);
                    interpreter.interpret(statements);

                } catch (Exception e) {
                    System.err.println("Calistirma hatasi: " + e.getMessage());
                }
            }).start();

        } catch (IOException e) {
            System.err.println("Dosya okunamadi: " + dosyaYolu);
        }
    }
}