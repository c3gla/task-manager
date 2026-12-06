package tasks;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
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
            for(Task t : tasks) {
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

            int choose;
            try {
                choose = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Podaj liczbę!");
                continue;
            }

            switch (choose) {
                case 1 -> {
                    System.out.print("Podaj nowe zadanie: ");

                    String description;

                    try {
                        description = scanner.nextLine();
                        if (description.isEmpty()) throw new IllegalArgumentException("Zadanie nie ma opisu.");
                    } catch (IllegalArgumentException e) {
                        System.out.println(e.getMessage());
                        continue;
                    }
                    Priority priority;
                    System.out.println("Wybierz priorytet zadania: ");
                    System.out.println("1. Niski \n2. Średni \n3. Wysoki");
                    System.out.print("Twój wybór: ");
                    int priorityChoose;
                    try {
                        priorityChoose = Integer.parseInt(scanner.nextLine());

                    } catch (NumberFormatException e) {
                        System.out.println("To nie liczba.");
                        continue;
                    }
                    switch (priorityChoose) {
                        case 1 -> priority = Priority.LOW;
                        case 2 -> priority = Priority.MEDIUM;
                        case 3 -> priority = Priority.HIGH;
                        default -> {
                            priority = Priority.LOW;
                            System.out.println("Brak takiej opcji. Ustawiono ważność LOW.");
                        }
                    }
                    System.out.println("Podaj termin wykonania w formacie rrrr-mm-dd lub wciśnij Enter, aby pominąć: ");
                    LocalDate parseDate = null;
                    while(true) {
                        String dueDate = scanner.nextLine();

                        if(dueDate.isBlank()) break;

                        try {
                            parseDate = LocalDate.parse(dueDate.trim());
                            break;
                        } catch (DateTimeParseException e) {
                            System.out.println("Błąd formatu: " + e.getMessage() + ". Spróbuj ponownie: ");
                        }
                    }


                    manager.addTask(new Task(description, priority, parseDate));
                    System.out.println("Zadanie dodano!");


                }
                case 2 -> manager.showTasks();

                case 3 -> {
                    manager.showTasks();
                    System.out.print("Podaj numer indeksu zadania do usunięcia: ");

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

                case 5 -> manager.showTasksSortedByPriority();

                case 6 -> {
                    System.out.print("Podaj priorytet (LOW/MEDIUM/HIGH): ");
                    try {
                        Priority priority = Priority.valueOf(scanner.nextLine().trim().toUpperCase());
                        manager.showTasksByPriority(priority);

                    } catch (IllegalArgumentException e) {
                        System.out.println("Błąd: " + e.getMessage());
                    }

                }

                case 7 -> manager.showOverdueTasks();

                case 8 -> manager.showStatistics();

                case 9 -> {
                    System.out.println("Podaj opis zadania: ");
                    String text;

                    try{
                        text = scanner.nextLine();
                        if(text.isEmpty()) throw new IllegalArgumentException("Opis jest pusty!");
                    } catch (IllegalArgumentException e) {
                        System.out.println(e.getMessage());
                        continue;
                    }

                    manager.showTasksContaining(text);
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
}
