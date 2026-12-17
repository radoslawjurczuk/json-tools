## JSON tools
Aplikacja dla programistów, którzy potrzebują przeformatować lub filtrować struktury danych zapisane w formacie JSON, a także porównać ze sobą struktury. JSON tools pozwala zarówno na zminifikowanie niezminifikowanej reprezentacji JSON, jak i na operację odwrotną (z dodaniem wszelkich odstępów i nowych linii). Aplikacja jest dostępna jako zdalne REST API, dzięki czemu można ją zintegrować z istniejącymi narzędziami.

## Uruchomienie
Wymagana jest Java 11.

```
java -jar json-tools-1.0.0.jar
```

## Zastosowanie

Aplikacja udostępnia REST API pod adresem `http://localhost:8080/api`. Wszystkie operacje wywołuje się metodą `POST`, a dane przesyła w treści żądania w formacie JSON.

| Endpoint | Opis |
|---|---|
| `/pretty` | formatuje JSON, dodając wcięcia i znaki nowej linii |
| `/minify` | zapisuje JSON w jednej linii, bez zbędnych odstępów |
| `/include?properties=a,b` | pozostawia tylko wskazane własności |
| `/exclude?properties=a,b` | usuwa wskazane własności |
| `/sort` | sortuje klucze alfabetycznie na każdym poziomie zagnieżdżenia |
| `/transform` | wykonuje kilka operacji w podanej kolejności |
| `/compare` | porównuje dwa teksty linia po linii i zwraca różnice |

Filtrowanie i sortowanie obejmują również obiekty zagnieżdżone.

### Funkcja pomocnicza

Przykłady korzystają z funkcji `jt`, która skraca zapis żądań. Należy ją zdefiniować w bieżącej sesji terminala.

**Linux (bash):**

```bash
jt() { curl -s -X POST "http://localhost:8080/api/$1" -H "Content-Type: application/json" -d "$2"; echo; }
```

**Windows (PowerShell):**

```powershell
function jt($op, $body) { (Invoke-WebRequest -UseBasicParsing -Method Post -Uri "http://localhost:8080/api/$op" -ContentType "application/json; charset=utf-8" -Body $body).Content }
```

### Przykłady

Poniższe polecenia mają taką samą postać w obu systemach.

**Formatowanie**

```
jt 'pretty' '{"imie":"Jan","wiek":20}'
```

```
{
  "imie" : "Jan",
  "wiek" : 20
}
```

**Minifikacja**

```
jt 'minify' '{ "imie" : "Jan",   "wiek" : 20 }'
```

```
{"imie":"Jan","wiek":20}
```

**Usunięcie wskazanych własności**

```
jt 'exclude?properties=haslo,wiek' '{"login":"jan","haslo":"123","wiek":20}'
```

```
{"login":"jan"}
```

**Pozostawienie wskazanych własności**

```
jt 'include?properties=login,wiek' '{"login":"jan","haslo":"123","wiek":20}'
```

```
{"login":"jan","wiek":20}
```

**Sortowanie kluczy**

```
jt 'sort' '{"wiek":20,"login":"jan","adres":{"miasto":"Poznań","kod":"60-965"}}'
```

```
{"adres":{"kod":"60-965","miasto":"Poznań"},"login":"jan","wiek":20}
```

**Łączenie operacji**

Pole `json` zawiera dokument zapisany jako tekst, dlatego znaki cudzysłowu należy w nim poprzedzić znakiem `\`. Dostępne typy operacji to `minify`, `pretty`, `include`, `exclude` i `sort`.

```
jt 'transform' '{"json":"{\"login\":\"jan\",\"haslo\":\"123\"}","operations":[{"type":"exclude","properties":["haslo"]},{"type":"pretty"}]}'
```

```
{
  "login" : "jan"
}
```

**Porównanie tekstów**

Znak nowej linii zapisuje się jako `\n`. Brak różnic oznacza pustą listę `[]`.

```
jt 'compare' '{"first":"a\nb\nc","second":"a\nX\nc"}'
```

```
[{"lineNumber":2,"left":"b","right":"X"}]
```

### Obsługa błędów

Błędy w danych wejściowych są zgłaszane kodem HTTP 400, a pole `error` w odpowiedzi zawiera opis problemu.

| Kod | Przyczyna |
|---|---|
| 400 | niepoprawny JSON, brak parametru `properties` lub nieznana operacja |
| 404 | nieprawidłowy adres |
| 405 | metoda inna niż `POST` |