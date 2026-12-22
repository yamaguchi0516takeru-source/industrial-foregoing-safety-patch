# Runtime acceptance checklist
Use a disposable copy of the world. Forge 47.4.10, IF 3.5.20, Titanium 3.8.32, Java 17.
1. Verify coremod transformations apply without errors; Gradle success alone does not validate ASM.
2. Verify ordinary tree harvest after 200 ticks with all preflight chunks loaded; compare drops, energy and queue behavior with unpatched baseline.
3. Test chunk boundary with missing chunks; verify server remains responsive and no forced loads occur.
4. Load missing chunks and wait at least 200 ticks; verify harvest resumes and no empty cache persists.
5. Save/reload and test multiple dimensions.
6. Stop and remove patch on any transformation error, stalled harvest, item loss or unexpected energy use.
Known limitations: conservative +/-101 block preflight; no 4096 visited-block limit; no transactional scan abort. Not production ready.
