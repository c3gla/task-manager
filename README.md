# Task Manager

Konsolowa aplikacja do zarządzania zadaniami napisana w Javie (Maven).

## Funkcje
- dodawanie zadań z priorytetem i opcjonalnym terminem
- usuwanie i oznaczanie zadań jako wykonane
- sortowanie i filtrowanie według priorytetu, lista zaległych zadań
- statystyki i wyszukiwanie po opisie
- zapis i odczyt zadań z pliku z bazy H2

## Uruchomienie
Wymagania: JDK 26.0.1, Maven.
- w IntelliJ: otwórz projekt i uruchom klasę `tasks.Main`
- testy: `mvn test`

## Struktura
- `Task`, `Priority` – model
- `TaskRepository`, `InMemoryTaskRepository`, `JdbcTaskRepository` – przechowywanie zadań
- `TaskManager` – logika aplikacji
- `TaskFileStorage` – zapis i odczyt z pliku (nie używany zamieniono zapisywanie danych do bazy)

## Znane ograniczenia
- zadania mają swoje unikalne id więc po usunięciu w liście zadań zostaje dziura

## Plan rozwoju
- REST API w Spring Boot
