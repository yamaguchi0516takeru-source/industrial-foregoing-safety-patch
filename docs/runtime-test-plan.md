# v0.2.2-dev runtime acceptance checklist
Use a disposable backup/copy, never the only copy of a world. Forge 47.4.10, IF 3.5.20, Titanium 3.8.32, Java 17.
1. Verify Forge starts without coremod errors and no missing-metadata warning for mod:ifsafety. Gradle success alone does not validate ASM application.
2. After 200 server ticks, harvest a normal tree. Confirm logs contain "bounded tree scan hook active" and "harvest guard hook active". Compare drops, energy, harvest range and queue behavior with unpatched IF.
3. Check trees near chunk boundaries with unloaded chunks; the scan must defer without forcing loads. Check other machines remain responsive.
4. Load missing chunks and wait 200 ticks; verify harvest resumes and no empty cache persists.
5. Test a large connected tree/forest exceeding 4096 inspected positions; no partial result should be harvested from the aborted scan.
6. Test ordinary crops, IF modded tree types, the leaf-shearing option, save/reload, dimension changes and two gatherers at matching coordinates in different dimensions.
7. If logs show errors, repeated unexpected deferrals, item loss, or stalls, stop immediately and remove the patch. Restore the backup if needed.
Known differences: scans now bound unique inspected positions including air; very large trees may be repeatedly deferred, scan traversal order can differ, harvest mutation still requires nearby 3x3 chunks. The queue head is also checked before returning harvest-eligible, so a fully deferred operation should not enter the ordinary paid harvest path. Energy accounting and runtime transformation compatibility still require verification.
