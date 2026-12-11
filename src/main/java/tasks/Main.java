package tasks;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        TaskManager manager = new TaskManager(new InMemoryTaskRepository());
        Scanner scanner = new Scanner(System.in);
        boolean running = true;
        TaskFileStorage taskFileStorage = new TaskFileStorage();
        Path path = Path.of("tasks.csv");
        try {
            List<Task> tasks = taskFileStorage.load(path);
            for (Task t : tasks) {
                manager.addTask(t);
            }
            System.out.println("Wczytano zadania");
        } catch (IOException e) {
            System.out.println("Nie wczytano zadań. Błąd: " + e.getMessage());
        }

        while (running) {
            System.out.println("1. Dodaj zadanie");
            System.out.println("2. Pokaż zadania");
            System.out.println("3. Usuń zadanie");
            System.out.println("4. Oznacz jako wykonane");
            System.out.println("5. Pokaż według priorytetu");
            System.out.println("6. Pokaż zadania o wybranym priorytecie");
            System.out.println("7. Pokaż zaległe");
            System.out.println("8. Statystyki");
            System.out.println("9. Szukaj");
            System.out.println("0. Wyjdź");

            System.out.print("Twój wybór: ");

            int choice;
            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Podaj liczbę!");
                continue;
            }

            switch (choice) {
                case 1 -> {
                    System.out.print("Podaj nowe zadanie: ");

                    String description = scanner.nextLine();

                    Optional<Priority> priority = loadPriority(scanner);
                    if(priority.isEmpty()) break;

                    System.out.println("Podaj termin wykonania w formacie rrrr-mm-dd lub wciśnij Enter, aby pominąć: ");
                    LocalDate parseDate = loadDate(scanner);
                    try {
                        manager.addTask(new Task(description, priority.get(), parseDate));
                        System.out.println("Zadanie dodano!");
                    } catch (IllegalArgumentException e) {
                        System.out.println(e.getMessage());
                    }

                }
                case 2 -> printTasks(manager.getTasks(), "Brak zadań.");

                case 3 -> {
                    printTasks(manager.getTasks(), "Brak zadań.");
                    System.out.print("Podaj numer id zadania do usunięcia: ");

                    try {
                        int id = Integer.parseInt(scanner.nextLine());
                        manager.deleteTask(id);
                        System.out.println("Zadanie usunięto!");
                    } catch (TaskNotFoundException e) {
                        System.out.println("Error: " + e.getMessage());
                    } catch (NumberFormatException e) {
                        System.out.println("Podaj liczbę!");
                    }

                }
                case 4 -> {
                    System.out.print("Podaj numer zadania, które oznaczyć jako wykonane: ");
                    try {
                        int id = Integer.parseInt(scanner.nextLine());
                        manager.markAsDone(id);
                        System.out.println("Zadanie oznaczono jako wykonane!");
                    } catch (TaskNotFoundException e) {
                        System.out.println("Error: " + e.getMessage());
                    } catch (NumberFormatException e) {
                        System.out.println("Podaj liczbę!");
                    }

                }

                case 5 -> printTasks(manager.getTasksSortedByPriority(), "Brak zadań.");

                case 6 -> {
                    Optional<Priority> priority = loadPriority(scanner);
                    if(priority.isEmpty()) break;
                    printTasks(manager.getTasksByPriority(priority.get()), "Brak zadań");
                }

                case 7 -> printTasks(manager.getOverdueTasks(), "Brak zadań.");

                case 8 -> {
                    try {
                        TaskStatistics statistics = manager.getStatistics();
                        System.out.println("Wszystkie: " + statistics.numberOfTasks());
                        System.out.println("Wykonane: " + statistics.numberOfCompletedTasks() +
                                " (" + String.format("%.2f", statistics.numberOfCompletedTasks() *100.0 / statistics.numberOfTasks()) + "%)");
                        statistics.tasksPerPriority().forEach((k,v) -> System.out.print(k + ": " + v));
                        System.out.println();

                    } catch (ArithmeticException e){
                        System.out.println(e.getMessage());
                    }
                }

                case 9 -> {
                    System.out.println("Podaj opis zadania: ");
                    String text;

                    try {
                        text = scanner.nextLine();
                        if (text.isEmpty()) throw new IllegalArgumentException("Opis jest pusty!");
                    } catch (IllegalArgumentException e) {
                        System.out.println(e.getMessage());
                        continue;
                    }

                    printTasks(manager.getTasksContaining(text), "Brak zadań o tym opisie.");
                }

                case 0 -> {
                    try {
                        taskFileStorage.save(manager.getAllTasks(), path);
                        System.out.println("Zapisano plik");
                    } catch (IOException e) {
                        System.out.println("Nie udało się zapisać pliku. Error: " + e.getMessage());
                    }
                    running = false;
                }

                default -> System.out.println("Brak takiej opcji");


            }


        }
        scanner.close();
    }

    private static void printTasks(List<Task> tasks, String emptyMessage) {
        if(tasks.isEmpty()) System.out.println(emptyMessage);

        for(Task task : tasks) System.out.println(task);
    }

    private static Optional<Priority> loadPriority(Scanner sc) {
        Optional<Priority> priority;
        System.out.println("Wybierz priorytet: ");
        System.out.println("1. Niski \n2. Średni \n3. Wysoki");
        System.out.print("Twój wybór: ");
        int priorityChoice;

        try {
            priorityChoice = Integer.parseInt(sc.nextLine());
            switch (priorityChoice) {
                case 1 -> priority = Optional.of(Priority.LOW);
                case 2 -> priority = Optional.of(Priority.MEDIUM);
                case 3 -> priority = Optional.of(Priority.HIGH);
                default -> {
                    System.out.println("Nie ustawiono priorytetu.");
                    priority = Optional.empty();
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("To nie liczba.");
            priority = Optional.empty();
        }

        return priority;
    }

    private static LocalDate loadDate(Scanner sc) {
        System.out.println("Podaj termin wykonania w formacie rrrr-mm-dd lub wciśnij Enter, aby pominąć: ");
        LocalDate parseDate = null;
        while (true) {
            String dueDate = sc.nextLine();
            if (dueDate.isBlank()) break;

            try {
                parseDate = LocalDate.parse(dueDate.trim());
                break;
            } catch (DateTimeParseException e) {
                System.out.println("Błąd formatu: " + e.getMessage() + ". Spróbuj ponownie: ");
            }
        }
        return parseDate;
    }
}
