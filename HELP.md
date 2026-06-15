# HELP.md

## Quick Start

Projekt to backend Spring Boot 3 dla aplikacji do projektowania i wyceny mebli, z rozbudowanym modułem `kitchen`.

### Wymagania

- Java 17
- PostgreSQL
- Maven Wrapper (`mvnw`, `mvnw.cmd`)

### Uruchomienie

Na Windows:

```powershell
./mvnw.cmd spring-boot:run
```

Na Unix/macOS:

```bash
./mvnw spring-boot:run
```

### Testy

```powershell
./mvnw test
```

### Dokumentacja repo

- [README.md](/D:/IT/JAVA/Aplikacje/furniture-application/furniture-api/README.md) - punkt startowy projektu
- [AGENTS.md](/D:/IT/JAVA/Aplikacje/furniture-application/furniture-api/AGENTS.md) - zasady pracy z testami i kontraktem
  wyjątków
- [docs/engineering-guidelines.md](/D:/IT/JAVA/Aplikacje/furniture-application/furniture-api/docs/engineering-guidelines.md) -
  dobre praktyki dla programistów i agentów
- [docs/CHANGELOG.md](/D:/IT/JAVA/Aplikacje/furniture-application/furniture-api/docs/CHANGELOG.md) - historia istotnych
  zmian

### Uwagi

- Aplikacja jest nadal w fazie developmentu.
- Seedy Liquibase są utrzymywane pod model pracy na czystej bazie.
- Przy zmianach backendowych aktualizujemy odpowiedni plik `.md`, żeby decyzje były widoczne w repo.
