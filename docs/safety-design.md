# Safety patch design
Target Forge 47.4.10, IF 3.5.20, Titanium 3.8.32. Inspect exact harvesting method descriptors before implementing. Defer harvesting before mutation if required chunks are unloaded. Never force-load chunks from the guard. Validate energy, drops and save/reload. No runtime patch implemented yet.
