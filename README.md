# MiP-Part-A

Paper plugin prototype for the MIP archive station (A).

## Build

Requires Java 21 and Gradle:

```bash
gradle build
```

The jar is generated in `build/libs/`.

## Compatibility

Compiled against Paper API 1.21.1. A NeoForge/Paper hybrid server is not automatically guaranteed to be compatible; test on the exact server distribution.

## Setup

1. Install the jar in the server's `plugins` directory.
2. Start the server once.
3. Stand near each intended chiseled bookshelf, look directly at it, and run `/miparchive setblock <stage>` for stages 1-5. The same physical shelf can be bound to all five stages to make its six slots refresh between groups.
4. Use `/miparchive start` to reset archive progress to stage 1.
5. Use `/miparchive status` to inspect progress.

## Current behavior

- Five groups, six archive entries per group.
- Each slot displays an archive title and opens a written book.
- Clicking slot 1 (the first slot) marks the current group complete and populates the next configured shelf.
- Progress is persisted in `progress.yml`.

## Known limitations

- Bukkit/Paper does not expose a reliable close callback for the vanilla written-book screen. For now, the key archive advances the stage when opened, not when the book is closed.
- The current archive text is a code-embedded draft; later edits to the archive content require a code update.
- The stage refresh is implemented by repopulating the configured chiseled bookshelf inventory. Configure all five stages to the same block if you want one shelf to refresh in place.
- Build and in-game testing on the target server are still required.
