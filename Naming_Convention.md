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
- Die Struktur folgt diesem Muster:

## Zusätzliche Empfehlungen
- Nutze beschreibende Branch-Namen, die den Inhalt verständlich machen.
- Vermeide direkte Commits auf `main` oder `dev`.

