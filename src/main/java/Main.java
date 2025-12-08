import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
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

                    default ->  {
                        String[] arguments = input.split(" ");
                        if (arguments.length > 0) {
                            executeExternalCommand(arguments);
                        }
                    }
                }

                System.out.print("$ ");
            }
        }
    }


    public static File findInPath(String command) {
        String pathEnv = System.getenv("PATH");
        String[] paths = pathEnv != null ? pathEnv.split(File.pathSeparator) : new String[0];
        for (String path : paths) {
            File dir = new File(path);
            File commandFile = new File(dir, command);
            if (commandFile.exists() && commandFile.canExecute()) {
                return commandFile;
            }
        }
        return null;

    }

    public static void executeExternalCommand(String[] args) throws IOException {
        if (args.length == 0) return;

        String command = args[0];
        File exe = findInPath(command);

        if (exe == null) {
            System.err.printf("%s: command not found%n", command);
            return;
        }

        // Build command for ProcessBuilder
        // First element = full path to executable (OS runs this)
        // Remaining elements = arguments as user typed
        String[] cmdArray = new String[args.length];
        cmdArray[0] = command; // argv[0] = program name
        if (args.length > 1) {
            System.arraycopy(args, 1, cmdArray, 1, args.length - 1); // copy real arguments
        }

        ProcessBuilder pb = new ProcessBuilder();
        pb.command().add(exe.getAbsolutePath()); // OS runs the executable
        pb.command().addAll(Arrays.asList(cmdArray)); // program sees argv[0..n]

        pb.redirectErrorStream(true);
        Process process = pb.start();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        try {
            process.waitFor();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

}
