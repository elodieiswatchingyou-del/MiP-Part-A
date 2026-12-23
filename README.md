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
3. Look at the intended chiseled bookshelf and run `/miparchive setblock 1`, then repeat for stages 2-5. You may bind all five stages to the same physical bookshelf.
4. (Optional) Look at a physical button and run `/miparchive setbindsearcher`. Pressing it displays the archive-searcher role and instructions. This is only an introduction button: it does not reserve the role or restrict who can use the archive.
5. Look at a separate physical button and run `/miparchive setrefresh`. This button manually advances the archive group.
6. Run `/miparchive start` to reset the puzzle to group 1 and refill the bookshelf with six books.
7. Use `/miparchive status` to inspect the current group, how many of its six entries have been opened, and whether the refresh and optional introduction buttons are bound.

## Archive flow

- Each group contains six archive entries.
- Opening an entry marks that slot as viewed. The count is shared and persisted in `plugins/MiPPartA/progress.yml`.
- The group does not change automatically. All six entries must have been opened before the refresh button can advance to the next group.
- Pressing the bound button before all six entries have been opened does nothing and reports how many remain.
- The same physical chiseled bookshelf can be reused for all five groups; the six visible book slots are repopulated only after the refresh button is pressed.
- After group 5, the next valid refresh completes the archive sequence.

## Notes

- The vanilla written-book screen does not provide a reliable Bukkit/Paper close callback. The plugin therefore records an entry when it is opened, not when it is closed.
- The six bookshelf inventory slots are populated with book items when the plugin starts and whenever a group is activated. If the bookshelf still renders empty on the hybrid server, check the server console for the plugin's bookshelf binding warning and verify the bound block is a chiseled bookshelf.
- Archive text is currently embedded in the Java source.
- Build and in-game testing on the target server are still required.
