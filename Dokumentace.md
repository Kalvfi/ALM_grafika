# Dokumentace projektu: Malování

Tento dokument popisuje vnitřní strukturu a uživatelské ovládání Java aplikace pro vektorově-rastrové kreslení základních geometrických tvarů. Aplikace plně spoléhá na vlastní implementaci algoritmů pro rasterizaci (Bresenhamova přímka, Midpoint Circle, Flood-fill).

## 1. Struktura projektu

Projekt je rozdělen do několika balíčků (packages) oddělujících logiku aplikace, datové modely a samotné vykreslování.

### Balíček `models`

Obsahuje datové reprezentace grafických prvků. Tvary jsou uchovávány jako objekty, což umožňuje jejich pozdější úpravy.

- `Point`: Základní třída pro uchování souřadnic (X, Y).

- `Shape`: Abstraktní třída definující společné vlastnosti tvarů (barva, tloušťka, styl) a metody pro manipulaci a kontroly vzdálenosti.

- `Line`, `Rectangle`, `Circle`, `Polygon`, `FillShape`: Konkrétní implementace jednotlivých tvarů.

- `LineStyle`: Enumerace definující styly čar (`SOLID`, `DASHED`, `DOTTED`).

- `ShapeCanvas`: Kontejner (kolekce) spravující všechny aktuálně nakreslené tvary na plátně.

### Balíček `rasters`

Definuje paměťové plátno, do kterého se zapisují jednotlivé pixely.

- `Raster`: Rozhraní pro práci s pixely (čtení, zápis, čištění).

- `RasterBufferedImage`: Implementace rastru využívající třídu `java.awt.image.BufferedImage`.

### Balíček `rasterizers`

Obsahuje algoritmy pro převod matematických modelů do pixelové mřížky rastru.

- `ShapeRasterizer`: Třída obsahující logiku pro vykreslení tvarů (obsahuje Bresenhamův algoritmus, algoritmus pro kružnici a nerekurzivní Flood-fill).

### Hlavní třída `App`

- Obsluhuje GUI postavené na knihovně Swing.

- Spravuje stavy aplikace (aktuálně vybraný nástroj, barva, tloušťka).

- Zachytává a zpracovává události z myši a klávesnice.

## 2. Uživatelské rozhraní a nástroje

Aplikace se ovládá primárně přes horní ToolBar a interakcí s plátnem.

### Dostupné nástroje

- **Čára**: Kreslení úsečky mezi dvěma body tažením myši.

- **Polygon**: Kreslení n-úhelníku postupným klikáním.

- **Obdélník**: Kreslení obdélníku/čtverce definovaného protilehlými rohy.

- **Kruh**: Kreslení kružnice definované středem a poloměrem.

- **Výplň**: Vyplnění ohraničené oblasti vybranou barvou (Flood-fill).

- **Guma**: Odstranění celého objektu  tažením myši přes jeho okraj (či výchozí bod u výplně).

- **Přesun / Úprava**: Umožňuje uchopit celý objekt a přesunout jej, případně uchopit jeho kontrolní body (zobrazené červeně) a změnit jeho tvar.

### Vlastnosti nástrojů

- **Barva**: Otevírá standardní dialog pro výběr barvy (Color Chooser).

- **Styl**: Rozbalovací seznam pro výběr stylu čáry (Plná, Přerušovaná, Tečkovaná). Mezery stylů dynamicky reagují na zvolenou tloušťku.

- **Tloušťka**: Slider nastavující tloušťku hrany v rozsahu 1 až 20 pixelů.

- **Smazat vše**: Tlačítko pro kompletní vyčištění plátna (odstranění všech objektů).

## 3. Klávesové zkratky

- **Pravé tlačítko myši / Dvojklik (v módu Polygon)**: Dokončí a uzavře aktuálně kreslený polygon.

- **Klávesa `SHIFT` (přidržení)**: Uzamkne kreslení do ortogonálních úhlů (zarovnání po 45° krocích).

- **Klávesa `CTRL` (přidržení)**: Dočasně vynutí tečkovaný styl čáry (bez nutnosti měnit nastavení v liště).

- **Klávesa `C`**: Rychlé smazání celého plátna.