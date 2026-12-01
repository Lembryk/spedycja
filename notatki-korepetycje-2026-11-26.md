# Spedycja — podsumowanie korepetycji (26.11.2026)

**Źródła:**
- `Nagrywanie (2).m4a` — 79,8 min, jakość średnia (dwa głosy, jeden cichy, dużo pauz przy pracy na ekranie)
- projekt IntelliJ `spedycja` (Spring Boot + PostgreSQL)

**Uwaga o transkrypcji:** nagranie było przepuszczone przez lokalny model STT (faster-whisper small). Część fraz jest zniekształcona — tam, gdzie sens nie jest pewny, jest to zaznaczone. Pełny, oczyszczony zapis: `transkrypcja-nagranie-2.txt`.

---

## 1. Przebieg spotkania (mapa czasu)

| Czas | Co się działo |
|---|---|
| 00:00–04:30 | Techniczne docieranie się: Discord, udostępnianie ekranu, dźwięk, „słyszysz mnie?" |
| 04:30–05:30 | Otwarcie projektu: „to jest spedycja, czyli nie samochody jeszcze" — na razie same zlecenia |
| 05:13–08:30 | Adnotacje w kodzie (`@Entity`, `@Id`, `@GeneratedValue`), przeglądanie klas; „Mock" — Mockito w testach |
| 09:30–10:05 | Tłumaczenie relacji: jedna klasa ma wielu uczniów, ale uczeń nie należy do kilku klas → relacja wiele-do-jednego |
| 10:00–14:00 | Pomysł na rozszerzenie: podpięcie zewnętrznego, darmowego API (limit ~3000 zapytań) + czytanie jego dokumentacji |
| 14:00–17:00 | „Czego brakuje w projekcie" — tutor: pisał tylko o spedycji, brakuje reszty modelu |
| 20:00–24:00 | IntelliJ: `Alt+Insert` (generowanie konstruktorów/getterów), tworzenie obiektów, refaktor zmiennych |
| 29:00–31:00 | Parametry vs argumenty; `Long` vs `long` (podkreślenie w edytorze) |
| 33:00–50:00 | Dalsza praca na kodzie, `isActive`, `dataPrzyjecia` („data przyjęcia zlecenia"), pierwsze endpointy |
| 50:00–53:00 | Nowy vs stary UI IntelliJ |
| 53:00–60:00 | GitHub: stare konto, logowanie, hasła (długość, kombinacje znaków) |
| 60:00–70:00 | Bezpieczeństwo kont: autoryzacja, 2FA, „z tyłu są zabezpieczenia" |
| 72:00–75:00 | Narzędzia AI w kodowaniu: podpięcie do terminala/IDE, „piszesz co ma zrobić i samo robi" |
| 73:00–75:00 | Sprawy osobiste: urzędy, opłaty, plan „w 3 miesiące wysyłać CV" |
| 75:00–79:48 | **Pominięte zgodnie z prośbą** (temat GTA/serwer) |

---

## 2. Projekt — stan faktyczny

Spring Boot 3.5.16, Java 21, Maven, PostgreSQL, Spring Data JPA, Spring Web.
Pakiet bazowy: `pl.uczelnia.spedycja`.

```
src/main/java/pl/uczelnia/spedycja/
├── SpedycjaApplication.java
├── controller/ZlecenieController.java     REST: POST /zlecenia
├── service/ZlecenieService.java           utworzZlecenie(nip, cena)
├── repository/
│   ├── KlientRepository.java              JpaRepository<Klient, Long> + findByNip
│   └── ZlecenieRepository.java            JpaRepository<Zlecenie, Long> + findByKlient
└── model/
    ├── Klient.java       @Entity: id, nazwaFirmy, nip, email
    ├── Zlecenie.java     @Entity: id, dataPrzyjecia, cena, klient(@ManyToOne),
    │                              orderAcceptance, orderCompletion, isActive
    ├── Driver.java       pusta klasa (szkic)
    ├── Route.java        szkic: start, end (Location)
    └── Location.java     szkic: name, zipCode
```

### Jedyny działający przepływ

```
POST /zlecenia?nip=123&cena=100.0
  → ZlecenieController.dodajZlecenie
  → ZlecenieService.utworzZlecenie
  → klientRepository.findByNip(nip)
      null → IllegalArgumentException("Nie ma takiego klienta")
  → new Zlecenie{ cena, klient, dataPrzyjecia = LocalDate.now() }
  → zlecenieRepository.save(...) → JSON z encji
```

### Konfiguracja

`application.properties`:
- `jdbc:postgresql://localhost:5432/spedycja`, user `Lembryk`
- `spring.jpa.hibernate.ddl-auto=update` (Hibernate sam tworzy/aktualizuje tabele)
- `spring.jpa.show-sql=true`

Test: `ZlecenieServiceTest` — Mockito (`@Mock` repozytoria, `@InjectMocks` serwis),
sprawdza wyjątek i jego komunikat. Test ręczny: `test.http`.

---

## 3. Co konkretnie było tłumaczone (merit)

### 3.1 Adnotacje JPA
- `@Entity` — klasa staje się tabelą.
- `@Id` + `@GeneratedValue(strategy = IDENTITY)` — klucz główny nadawany przez bazę.
- `@ManyToOne` na `Zlecenie.klient` — wiele zleceń może wskazywać jednego klienta
  (w bazie kolumna `klient_id`).
- `ddl-auto=update` — dlatego tabele powstają bez ręcznego SQL-a.

### 3.2 Relacje — zasada z nagrania
Jedna klasa może mieć wielu uczniów (30), ale jeden uczeń nie należy do kilku klas.
Czyli: po stronie „wielu" (`Zlecenie`) dajesz `@ManyToOne`; po stronie „jednego"
(`Klient`) opcjonalnie `@OneToMany(mappedBy = "klient")` — lista zleceń klienta.
To jest dokładnie ten kierunek, w którym idzie `findByKlient`.

### 3.3 IntelliJ
- `Alt+Insert` → Generate: konstruktory, gettery/settery, `toString`, equals/hashCode.
- Refaktor zmiennej/typu zmienia wszystkie użycia — stąd „czasem zmienna nagle robi się w typie".
- Ostrzeżenia (żółte podkreślenia) to nie błędy — np. `Long` vs `long`.

### 3.4 `Long` vs `long` (wątek z 30:16)
- `long` — typ prosty, nie może być `null`.
- `Long` — opakowanie (boxing), może być `null`, wymagane m.in. przez JPA dla kluczy.
- W encji `id` jest `Long` — poprawnie; mieszanie jednego i drugiego w sygnaturach
  powoduje ostrzeżenia i niepotrzebne autoboxowanie.

### 3.5 `isActive` (wątek z 41:43)
Pole `boolean isActive` → getter konwencją JavaBeans to `isActive()`, setter `setActive(boolean)`.
Uwaga: z prefiksem `is` w nazwie pola Hibernate może mapować kolumnę jako `active`.

### 3.6 Parametry vs argumenty (wątek z 29:14)
- **parametr** — zmienna w deklaracji metody (`utworzZlecenie(String nip, Double cena)`),
- **argument** — konkretna wartość przekazana przy wywołaniu (`"123", 100.0`).

### 3.7 Endpointy i DTO
- Endpoint = adres + metoda HTTP (`POST /zlecenia`), mapowany przez `@RequestMapping`/`@PostMapping`.
- Zwracanie encji bezpośrednio z kontrolera to skrót na potrzeby nauki; docelowo DTO
  (stąd TODO „zrób dto") — kontroluje, jakie pola wychodzą na zewnątrz i chroni przed
  cyklem `Zlecenie → Klient → zlecenia → …` przy serializacji JSON.

### 3.8 Zewnętrzne API (wątek z 10:00–14:00)
Szukanie darmowego API z limitem ok. 3000 zapytań (do nauki wystarczy), czytanie dokumentacji
i plan podpięcia go do projektu. Z nagrania nie wynika jednoznacznie, które API wybrane —
sens: wzbogacić projekt o dane z zewnątrz zamiast trzymać wszystko w bazie.

### 3.9 GitHub / konta (53:00–70:00)
- Stare konto GitHub z pierwszych projektów, próba logowania, hasła (długość, kombinacje znaków).
- Wątek o autoryzacji i 2FA: „z tyłu są zabezpieczenia" — czyli kod jednorazowy / weryfikacja.
- Wniosek praktyczny: konto na GitHub jest potrzebne, żeby projekt miał repozytorium i historię.

### 3.10 Narzędzia AI w kodowaniu (72:00–75:00)
Rozmowa o tym, że asystent podpięty do terminala/IDE robi robotę sam: piszesz, co ma zrobić,
a on wykonuje — „działa jak terminal". Bez konkretnej decyzji, raczej kierunek na przyszłość.

---

## 4. Luki w projekcie (do zrobienia)

**Blokujące:**
1. Brak `KlientController` + `KlientService` — nie da się dodać klienta przez API,
   więc `POST /zlecenia` zawsze kończy się „Nie ma takiego klienta".
2. `Zlecenie`: `orderAcceptance`, `orderCompletion`, `isActive` nie mają getterów/setterów —
   Hibernate je widzi (dostęp przez pole), ale kod nie może ich ustawić.

**Jakość / poprawność:**
3. `findByNip` zwraca `Klient` (może być `null`) — lepiej `Optional<Klient>`.
4. Brak walidacji (`@Valid`, `@NotBlank` na NIP, `@Positive` na cenie).
5. Brak obsługi wyjątków — `IllegalArgumentException` leci jako HTTP 500, powinno być 400/404
   (`@RestControllerAdvice`).
6. Encje zwracane bezpośrednio → DTO (TODO w kontrolerze).
7. `Driver`, `Route`, `Location` — szkice bez adnotacji JPA; `Route`/`Location` nie są encjami.
8. `test.http` używa NIP-u `123`, którego nie ma w bazie.

**Funkcje z TODO w kodzie:**
- anulowanie zlecenia (zmiana statusu, nie `DELETE`),
- `GET /zlecenia/{id}`,
- `GET /zlecenia?klientId=...` (lista zleceń klienta — `findByKlient` już jest),
- `GET /zlecenia` (wszystkie),
- tworzenie klienta + szukanie po mailu / NIP / id.

---

## 5. Ściąga — pojęcia z tego spotkania

| Pojęcie | Znaczenie w tym projekcie |
|---|---|
| `@Entity` | klasa = tabela w PostgreSQL |
| `@Id` + `IDENTITY` | klucz główny z bazy (`SERIAL`) |
| `@ManyToOne` | wiele zleceń → jeden klient |
| `JpaRepository<T, ID>` | gotowe CRUD + `findByX` z nazwy metody |
| `ddl-auto=update` | Hibernate tworzy/aktualizuje schemat |
| `@Service` / `@RestController` | ziarna Springa: logika / warstwa HTTP |
| DTO | obiekt „na zewnątrz", oddzielony od encji |
| `Alt+Insert` | generowanie kodu w IntelliJ |
| `Long` vs `long` | opakowanie (nullable) vs typ prosty |
| `isActive()` | getter dla pola `boolean isActive` |
| parametr / argument | deklaracja / wartość przy wywołaniu |

---

## 6. Pominięte

Ostatni wątek (ok. 75:00–79:48) dotyczył GTA/serwera — pominięty zgodnie z poleceniem.

---

## 7. Pliki

- `notatki-korepetycje-2026-11-26.md` — ten dokument
- `transkrypcja-nagranie-2.txt` — automatyczna transkrypcja z timestampami (z błędami)
