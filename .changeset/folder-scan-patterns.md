---
"hiddenlayer-sdk-java-ledger": minor
---

Folder scans match file patterns the way the Python and TypeScript SDKs do. A pattern without a `/`, such as `*.md` or `*.safetensors`, now matches a file's name wherever the file is in the folder, and a pattern with a `/` matches the file's path inside the folder. The default ignore patterns therefore leave out `.txt`, `.md` and `.lock` files and `.gitattributes`, which every folder scan used to upload, and an allowlist such as `*.safetensors` no longer leaves nothing to scan. Custom ignore patterns now add to `ScanFolderOptions.DEFAULT_IGNORE_FILE_PATTERNS` instead of replacing them, so passing your own list no longer brings those files back. Patterns that start with `**/` keep working and also match files at the top of the folder.
