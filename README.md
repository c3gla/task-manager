# Task Manager

Konsolowa aplikacja do zarządzania zadaniami napisana w Javie (Maven).

## Funkcje
- dodawanie zadań z priorytetem i opcjonalnym terminem
- usuwanie i oznaczanie zadań jako wykonane
- sortowanie i filtrowanie według priorytetu, lista zaległych zadań
- statystyki i wyszukiwanie po opisie
- zapis i odczyt zadań z pliku `tasks.csv`

## Uruchomienie
Wymagania: JDK 26.0.1, Maven.
- w IntelliJ: otwórz projekt i uruchom klasę `tasks.Main`
- testy: `mvn test`

## Struktura
- `Task`, `Priority` – model
- `TaskRepository`, `InMemoryTaskRepository` – przechowywanie zadań
- `TaskManager` – logika aplikacji
- `TaskFileStorage` – zapis i odczyt z pliku

## Znane ograniczenia
- opis zadania nie może zawierać znaku `;` (format pliku)
- zadania zapisują się tylko przy wyjściu z programu (opcja 0)

## Plan rozwoju
- baza danych zamiast pamięci i pliku
- REST API w Spring Boot
