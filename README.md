# SLIM Language — IntelliJ IDEA Plugin

Full syntax highlighting, code folding, color customization, and `~ ` commenting for `.slm` files.

## Requirements

- IntelliJ IDEA 2023.2+ (Community or Ultimate)
- Java 17+
- Gradle 8.5+

## Build

```bash
cd intellij-slim
./gradlew buildPlugin        # produces build/distributions/intellij-slim-1.0.0.zip
./gradlew runIde             # opens a sandbox IDE for testing
```

## Install

### From ZIP (local build)
1. Build the plugin: `./gradlew buildPlugin`
2. Open IntelliJ IDEA
3. Go to **Settings** → **Plugins** → ⚙ → **Install Plugin from Disk...**
4. Select `build/distributions/intellij-slim-1.0.0.zip`
5. Restart IntelliJ IDEA

### From JetBrains Marketplace
Search **"SLIM Language"** in Settings → Plugins → Marketplace (once published).

## Features

| Feature | Description |
|---|---|
| Syntax highlighting | All SLIM constructs coloured |
| Code folding | `=== BLOCK … === /BLOCK` regions collapse |
| Color customization | Settings → Editor → Color Scheme → SLIM |
| Line commenting | `Ctrl+/` inserts `~ ` line comment |
| File type icon | `.slm` files shown with SLIM icon |

## Highlighting Colours (defaults inherit from scheme)

| Construct | Default attribute |
|---|---|
| `@key` | Metadata (grey) |
| `@+key` | Function declaration (teal) |
| Header value | String (orange) |
| `~ comment` | Line comment (green) |
| `=== BLOCK` | Class name (purple) |
| `> DIRECTIVE` | Function call (yellow) |
| `:schema` | Instance method (green) |
| `$var` | Instance field (orange) |
| `# Heading` | Label (white bold) |

## Customizing Colors

Settings → Editor → Color Scheme → **SLIM** — all token types are configurable per theme.

## Project Structure

```
intellij-slim/
├── build.gradle.kts
├── gradle.properties            ← version / platform config
└── src/main/kotlin/dev/slim/
    ├── SLIMLanguage.kt           ← Language singleton
    ├── SLIMFileType.kt           ← FileType (.slm extension)
    ├── SLIMTokenTypes.kt         ← Token type constants
    ├── SLIMLexer.kt              ← Line-based tokenizer
    ├── SLIMParserDefinition.kt   ← Language registration
    ├── SLIMFile.kt               ← PSI file
    ├── SLIMSyntaxHighlighter.kt  ← Token → colour mapping
    ├── SLIMSyntaxHighlighterFactory.kt
    ├── SLIMColorSettingsPage.kt  ← Settings UI
    ├── SLIMFoldingBuilder.kt     ← Block folding
    ├── SLIMBracketMatcher.kt     ← Bracket matching
    └── SLIMCommenter.kt          ← ~ line comment
```
