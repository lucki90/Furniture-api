# AGENTS.md

## Cel
Ten plik definiuje standard pisania testow jednostkowych w projekcie. Przy kazdej zmianie testow stosuj ponizsze zasady.

## Zasady ogolne
1. Stosuj wzorzec Arrange / Act / Assert.
2. Kazdy test ma jedna jasna intencje i czytelna nazwe.
3. Unikaj duplikacji (DRY) w danych testowych i asercjach.
4. Dla testow pozytywnych i negatywnych dawaj osobne przypadki.
5. Preferuj testy szybkie, deterministyczne i bez zaleznosci zewnetrznych.

## Parametryzacja testow (wymagane, gdy sa podobne przypadki)
Uzywaj `@ParameterizedTest`, gdy:
- roznia sie tylko dane wejsciowe i oczekiwany wynik,
- sa 2+ niemal identyczne testy,
- testujesz granice i wartosci skrajne.

Preferencje:
- `@ValueSource` dla pojedynczego parametru,
- `@CsvSource` dla kilku prostych parametrow,
- `@MethodSource` dla bardziej zlozonych scenariuszy.

## SonarQube - reguly, ktorych nalezy pilnowac
1. **Scalanie duplikatow**: "Replace these X tests with a single Parameterized one" -> zrob `@ParameterizedTest`.
2. **Lancuch asercji**: "Join these multiple assertions subject to one assertion chain" -> uzyj jednego `assertThat(...)` z chainem.
3. **HashCode**: "Use assertThat(actual).hasSameHashCodeAs(expected) instead" -> nie porownuj `hashCode()` recznie.
4. **ToString**: "Use hasToString(expectedString) instead" -> preferuj `assertThat(obj).hasToString(...)`.
5. **Comparable**: "Use isEqualByComparingTo" -> preferuj `assertThat(actual).isEqualByComparingTo(expected)`.
6. **Temp variable return**: "Immediately return this expression..." -> usuwaj zbedne zmienne tymczasowe przed `return`.
7. **Mockito eq(...)**: jesli wszystkie argumenty sa stale, nie uzywaj `eq(...)` - przekazuj wartosci bezposrednio.
8. **Deprecated API**: nie uzywaj metod/klas oznaczonych `@Deprecated`/`forRemoval=true`.

## Kontrakt wyjatkow (error-contract-v1.1)
**Wszystkie wyjatki domenowe musza zgodne z kontraktem błędów v1.1.**

### Struktura wyjatku
Wyjątek posiada dwa niezależne pola:
- `code` (wymagane) - identyfikator błędu dla i18n (np. `ex.auth.invalid.credentials`)
- `logMessage` (wymagane) - opisowa wiadomość dla logów i debugowania

**W testach:** Sprawdzaj OBA pola oddzielnie:
```java
SomeException exception = assertThrows(SomeException.class, () -> service.doSomething());
assertEquals("ex.specific.error.code", exception.getCode());
assertEquals("Descriptive message for logs", exception.getLogMessage());
```

**NIE RÓB:**
```java
assertThatThrownBy(...).hasMessageContaining("tekst"); // ❌ message = code, pomieszasz logike
```

### Zasady rzucania wyjatkow
1. **Zawsze podawaj `code`** - wszystkie wyjatki domenowe wymagają kodu (np. `new AuthException("ex.auth.invalid.refresh.token", "...")`).
2. **`logMessage` to opis dla logs/supportu** - ma zawierać szczegóły przydatne przy debugowaniu.
3. **Konwencja kodów**: wszystkie kody zaczynają się od `ex.` (np. `ex.project.not.found`, `ex.validation.failed`, `ex.cabinets.overlap`).
4. **Nie polegaj na `RuntimeException.getMessage()`** - to pole jest zarezerwowane dla `code`. Używaj getterów `getCode()` i `getLogMessage()`.

### Testowanie wyjatkow
Wzorzec do naśladowania (per AGENTS.md):
```java
@Test
void shouldThrowWhenCondition() {
    // arrange
    Thing thing = prepareThing();
    
    // act & assert
    SomeException ex = assertThrows(SomeException.class, 
        () -> service.doRiskyOperation(thing));
    
    // Sprawdzaj OBA pola
    assertEquals("ex.specific.code", ex.getCode());
    assertEquals(true, ex.getLogMessage().contains("relevant context"));
}
```

## Dobre praktyki asercji
- Preferuj AssertJ (`assertThat`) i czytelne komunikaty.
- Dla obiektow z wieloma polami preferuj `extracting(...).containsExactly(...)`.
- **Dla wyjatkow:** Oddzielnie asertuj `code` i `logMessage` (nie łącz ich za pomocą `hasMessageContaining`).

## Struktura testow
- Grupuj testy przez `@Nested` wedlug odpowiedzialnosci.
- Utrzymuj nazwy testow opisowe i spojne.
- Helpery testowe trzymaj lokalnie w klasie, jesli nie sa wspoldzielone.

## Ostrzezenia IDE - prewencja (wymagane)
1. **Brak martwego kodu testowego**: usuwaj nieuzywane metody helper, nieuzywane pola i nieuzywane importy.
2. **Helpery bez stalych parametrow**: jesli parametr helpera zawsze ma jedna wartosc, usun go z sygnatury i ustaw wartosc stale wewnatrz helpera.
3. **Mocki musza byc realnie uzyte**: jesli pole `@Mock` sluzy tylko do konstruktora kontrolera, tworz kontroler jawnie w `setUp()` zamiast polegac na `@InjectMocks`.
4. **Diamond operator**: preferuj `new ArrayList<>()` zamiast jawnych argumentow typu (`new ArrayList<Foo>()`).
5. **Stale dane testowe**: parametry typu `id`, `height`, `width` przekazuj do helperow tylko gdy sa rzeczywiscie zmienne miedzy testami.
6. **Spojnosc fabryk testowych**: trzymaj tylko helpery faktycznie wykorzystywane; usuwaj publiczne utility, ktore nie maja call-site.

## Checklist przed commitem (testy)
- [ ] Brak zduplikowanych testow, ktore mozna sparametryzowac.
- [ ] Brak recznego porownywania `hashCode()`.
- [ ] Brak wielu oddzielnych `assertThat` na tym samym obiekcie bez potrzeby.
- [ ] Brak deprecated API w testach.
- [ ] Brak warningow "method/field is never used" w zmienianych klasach testowych.
- [ ] Brak warningow "Value of parameter is always ..." w helperach testowych.
- [ ] Brak warningow dot. jawnych argumentow typu, gdy mozliwy jest `<>`.
- [ ] Brak nieuzywanych importow po refaktoryzacji.
- [ ] **Testy wyjatkow:** Asertuj `code` i `logMessage` oddzielnie (nie `hasMessageContaining`).
- [ ] **Kody bledow:** Wszystkie kody rozpoczynają się od `ex.` i zgadzają się z kontraktem v1.1.
- [ ] Testy lokalnie przechodza.
