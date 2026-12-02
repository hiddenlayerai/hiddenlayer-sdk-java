---
"hiddenlayer-sdk-java-ledger": major
---

Folder scans match file patterns the way the Python and TypeScript SDKs do, so the default ignore patterns and plain allowlists work.

- A pattern without a `/`, such as `*.md` or `*.safetensors`, matches a file's name wherever the file is in the folder. Such patterns used to match nothing, so every folder scan uploaded `.txt`, `.md` and `.lock` files and `.gitattributes`, and an allowlist such as `*.safetensors` left nothing to scan.
- A pattern with a `/`, such as `weights/*.bin`, matches the file's path inside the folder. A pattern that starts with the folder's path as given, as 3.0.0 required, still matches, as if that prefix weren't there.
- A `**/` that starts a folder also matches no folder, inside braces too: `**/*.json` matches `config.json`, and `weights/**/*.bin` and `weights/{**/*.bin,*.onnx}` match `weights/model.bin`.
- A folder that is a symbolic link is scanned. It used to fail with no files to scan. If the link is retargeted during the scan, files are still read from the folder it pointed to when they were listed. Links to folders inside the scanned folder are still not followed, and links to files are still read as those files.

Breaking changes:

- Custom ignore patterns add to `ScanFolderOptions.DEFAULT_IGNORE_FILE_PATTERNS` instead of replacing them, as in the Python and TypeScript SDKs. An empty or custom ignore list no longer brings back `.txt`, `.md` and `.lock` files, `.gitattributes` or `.git` contents, and neither does an allow pattern such as `*.txt`.
- Patterns match only inside the folder. Except for a pattern that starts with the folder's path as given, a pattern no longer matches the folder's own path or the folders above it, so `*/private/*` for the folder `models` now means a `private` folder one level inside `models`.
- Patterns are globs, as the `ScanFolderOptions` Javadoc describes: `?` no longer matches a `/`, `{a,b}` matches either alternative instead of throwing, `[!a-z]` negates a set, and regular-expression characters such as `+` and `$` match themselves. A set that names `/`, such as `[a/b]`, and a trailing `\` throw a `PatternSyntaxException`. On Windows, matching ignores case, and `\` still separates folders, so patterns such as `C:\models\private\*` keep matching.
