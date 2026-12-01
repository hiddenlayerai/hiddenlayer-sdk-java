---
"hiddenlayer-sdk-java-ledger": minor
---

Folder scans match file patterns the way the Python and TypeScript SDKs do, so the default ignore patterns and plain allowlists work.

- A pattern without a `/`, such as `*.md` or `*.safetensors`, matches a file's name wherever the file is in the folder. Such patterns used to match nothing, so every folder scan uploaded `.txt`, `.md` and `.lock` files and `.gitattributes`, and an allowlist such as `*.safetensors` left nothing to scan.
- A pattern with a `/`, such as `weights/*.bin`, matches the file's path inside the folder. Patterns that start with the folder's path, as 3.0.0 required, still match.
- Each `**/` also matches no folder: `**/*.json` matches `config.json`, and `weights/**/*.bin` matches `weights/model.bin`.
- A folder that is a symbolic link is scanned. It used to fail with no files to scan. Links to folders inside the scanned folder are still not followed.

Behavior changes:

- Custom ignore patterns add to `ScanFolderOptions.DEFAULT_IGNORE_FILE_PATTERNS` instead of replacing them, as in the Python and TypeScript SDKs. An empty or custom ignore list no longer brings back `.txt`, `.md` and `.lock` files, `.gitattributes` or `.git` contents, and neither does an allow pattern such as `*.txt`.
- Patterns are globs in the syntax of `FileSystem.getPathMatcher`: `?` no longer matches a `/`, `{a,b}` matches either alternative instead of throwing, and regular-expression characters such as `+` and `$` match themselves. On Windows, matching ignores case.
