import java.io.File;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.print("$ ");
            List<String> commands = List.of("exit", "echo", "type");
            while (scanner.hasNextLine()) {

                String input = scanner.nextLine();

                String command = input.split(" ")[0];

                switch (command) {
                    case "exit" -> System.exit(0);
                    case "echo" -> System.out.println(input.split(" ", 2)[1]);
                    case "type" -> {
                        boolean isCommand = false;
                        String commandToCheck = input.split(" ", 2)[1];
                        if (commands.contains(commandToCheck)) System.out.printf("%s is a shell builtin%n", commandToCheck);
                        else {
                            String pathEnv = System.getenv("PATH");
                            String[] paths = pathEnv != null ? pathEnv.split(File.pathSeparator) : new String[0];
                            for (String path : paths) {
                                File dir = new File(path);
                                File commandFile = new File(dir, commandToCheck);
                                if (commandFile.exists() && commandFile.canExecute()) {
                                    isCommand = true;
                                    System.out.printf("%s is %s%n", commandToCheck, commandFile.getAbsolutePath());
                                }
                            }

                            if (!isCommand) System.out.printf("%s: not found%n", commandToCheck);
                        }
                    }

                    default -> System.err.printf("%s: command not found%n", input);
                }

                System.out.print("$ ");
            }
        }
    }
}
