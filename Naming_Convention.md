# GitLab Naming Conventions

## Branch Naming
Branches sollen nach folgendem Schema benannt werden:

```
<issue-type>/<issue-nr>-issue-name
```

### Erlaubte Issue-Typen:
- `feature` – Für neue Funktionen oder Erweiterungen
- `fix` – Für Bugfixes
- `refactor` – Für Code-Umstrukturierungen ohne Änderung des Verhaltens

### Beispiel:
- `feature/1234-add-user-authentication`
- `fix/5678-fix-login-bug`
- `refactor/9101-improve-database-performance`

## Commit Messages
- Commit Messages sollen auf Englisch sein.
- Sie sollten in Kleinbuchstaben geschrieben werden.

### Merge Request Naming
### Ein einzelnes Issue
Merge Requests sollten nach folgendem Schema benannt werden:

```
<issue-nr>-issue-name
```

**Beispiele:**
- `1234-add-user-authentication`
- `5678-fix-login-bug`
- `9101-improve-database-performance`

### Mehrere Issues
Falls mehrere Issues im Merge Request enthalten sind, sollte die Beschreibung folgende Struktur haben:

**Titel:** Sollte eine zusammenfassende Bezeichnung für den Merge Request enthalten.



**Beispiel:**

**Titel:** `authentication improvements`

**Beschreibung:**
```
Issues im Merge Request:
- 1234-add-user-authentication
- 5678-fix-login-bug
```

## Zusätzliche Empfehlungen
- Nutze beschreibende Branch-Namen, die den Inhalt verständlich machen.
- Vermeide direkte Commits auf `main` oder `dev`.

