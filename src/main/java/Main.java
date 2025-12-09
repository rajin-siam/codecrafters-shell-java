import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.print("$ ");
            List<String> commands = List.of("exit", "echo", "type", "pwd", "cd");
            while (scanner.hasNextLine()) {

                String input = scanner.nextLine();

                String command = input.split(" ")[0];

                switch (command) {
                    case "exit" -> System.exit(0);
                    case "echo" -> System.out.println(input.split(" ", 2)[1]);
                    case "pwd" -> printCurrentWorkingDirectory();
                    case "cd" -> changeDirectory(input.split(" ", 2)[1]);
                    case "type" -> {
                        String commandToCheck = input.split(" ", 2)[1];
                        if (commands.contains(commandToCheck)) {
                            System.out.printf("%s is a shell builtin%n", commandToCheck);
                        } else {
                            File exe = findInPath(commandToCheck);
                            if (exe != null) {
                                System.out.printf("%s is %s%n", commandToCheck, exe.getAbsolutePath());
                            } else {
                                System.out.printf("%s: not found%n", commandToCheck);
                            }
                        }
                    }

                    default -> executeExternalCommand(input.split(" "));
                }

                System.out.print("$ ");
            }
        }
    }


    private static File findInPath(String command) {
        String pathEnv = System.getenv("PATH");
        if (pathEnv != null) {
            for (String path : pathEnv.split(File.pathSeparator)) {
                File commandFile = new File(path, command);
                if (commandFile.exists() && commandFile.canExecute()) {
                    return commandFile;
                }
            }
        }
        return null;
    }

    private static void executeExternalCommand(String[] args) throws IOException {
        if (args.length == 0) return;

        if (findInPath(args[0]) == null) {
            System.err.printf("%s: command not found%n", args[0]);
            return;
        }

        Process process = new ProcessBuilder(args)
                .redirectErrorStream(true)
                .start();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
            process.waitFor();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void printCurrentWorkingDirectory() {
        String currentDirectory = System.getProperty("user.dir");
        System.out.println(currentDirectory);
    }

    public static void changeDirectory(String directoryPath) {

        if (directoryPath.equals("~")) {
            directoryPath = System.getenv("HOME");
        }

        try {
            File newDirectory = new File(directoryPath);

            if (!newDirectory.isAbsolute()) {
                newDirectory = new File(System.getProperty("user.dir"), directoryPath);
            }

            if (newDirectory.exists() && newDirectory.isDirectory()) {
                System.setProperty("user.dir", newDirectory.getCanonicalPath());
            } else {
                System.err.println("cd: " + directoryPath + ": No such file or directory");
            }
        } catch (IOException e) {
            System.err.println("cd: Error resolving path: " + e.getMessage());
        }
    }



}
