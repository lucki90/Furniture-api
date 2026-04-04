# CLAUDE.md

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

## Dobre praktyki asercji
- Preferuj AssertJ (`assertThat`) i czytelne komunikaty.
- Dla obiektow z wieloma polami preferuj `extracting(...).containsExactly(...)`.
- Dla wyjatkow asertuj typ i istotny fragment komunikatu.

## Struktura testow
- Grupuj testy przez `@Nested` wedlug odpowiedzialnosci.
- Utrzymuj nazwy testow opisowe i spojne.
- Helpery testowe trzymaj lokalnie w klasie, jesli nie sa wspoldzielone.

## Checklist przed commitem (testy)
- [ ] Brak zduplikowanych testow, ktore mozna sparametryzowac.
- [ ] Brak recznego porownywania `hashCode()`.
- [ ] Brak wielu oddzielnych `assertThat` na tym samym obiekcie bez potrzeby.
- [ ] Brak deprecated API w testach.
- [ ] Testy lokalnie przechodza.

