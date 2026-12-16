# Breaking API Changes: v4.x → v5.0.0

v5.0.0 changes how a folder scan matches its allow and ignore patterns, to match the Python and TypeScript SDKs. It affects `scanFolder` on `client.modelScanner()` and `AsyncModelScanner`, whether the patterns come in a `ScanFolderOptions` or as arguments. No method, type or signature changes, so code that compiled against v4.x compiles against v5.0.0, but the same patterns can select other files. Review every allow and ignore pattern you pass.

## Contents

1. [Default ignore patterns](#default-ignore-patterns)
2. [Where a pattern matches](#where-a-pattern-matches)
3. [Glob syntax](#glob-syntax)
4. [Patterns whose meaning changed](#patterns-whose-meaning-changed)
5. [Folder links](#folder-links)
6. [Migration checklist](#migration-checklist)

## Default ignore patterns

Your ignore patterns add to `ScanFolderOptions.DEFAULT_IGNORE_FILE_PATTERNS` instead of replacing them, and the defaults take effect:

| | v4.x | v5.0.0 |
|---|---|---|
| No ignore patterns given | `.git` contents left out; `.txt`, `.md` and `.lock` files and `.gitattributes` uploaded, because their patterns matched no file | `.txt`, `.md` and `.lock` files, `.gitattributes` and `.git` contents left out |
| Ignore patterns given, or an empty list | only those patterns apply; `.git` contents uploaded too | those patterns and the defaults apply |

No allow pattern brings back a file the defaults leave out: `*.txt` as the only allow pattern leaves nothing to scan.

```java
// v4.x
List<String> ignore = new ArrayList<>(ScanFolderOptions.DEFAULT_IGNORE_FILE_PATTERNS);
ignore.add("**/*.onnx");
ScanFolderOptions options = ScanFolderOptions.builder()
    .modelName("resnet50")
    .path("models")
    .ignoreFilePatterns(ignore)
    .build();

// v5.0.0
ScanFolderOptions options = ScanFolderOptions.builder()
    .modelName("resnet50")
    .path("models")
    .ignoreFilePatterns(Arrays.asList("*.onnx"))
    .build();
```

The v4.x code keeps working: a default listed again is matched once.

## Where a pattern matches

v4.x matched each pattern against the whole path of a file as the folder walk gave it, starting with the folder's path as you passed it, such as `models/weights/model.bin` for the folder `models`. On Windows that path used `\`, so a pattern with a `/` matched no file, and `*` and `?` also matched across folders: there `*.txt` left out `.txt` files at any depth, and `.git` contents were uploaded. The rest of this guide gives the v4.x behavior on macOS and Linux.

In v5.0.0 a pattern matches only inside the folder:

- A pattern without a `/`, such as `*.safetensors`, matches a file's name wherever the file is in the folder. In v4.x it matched no file, so an allowlist of such patterns left nothing to scan, and the scan threw `IllegalArgumentException: No files found to scan in directory`.
- A pattern with a `/`, such as `weights/*.bin`, matches the file's path inside the folder: `models/weights/model.bin` is `weights/model.bin`.
- A pattern that starts with the folder's path as you passed it, as v4.x required, such as `models/weights/*.bin`, still matches, as if that prefix weren't there. The prefix is the path exactly as passed: for the folder `/data/models` it is `/data/models/`, not `models/`.
- No other pattern matches the folder's own path or the folders above it.

```java
// v4.x
ScanFolderOptions options = ScanFolderOptions.builder()
    .modelName("resnet50")
    .path("models")
    .allowFilePatterns(Arrays.asList("models/*.safetensors"))
    .build();

// v5.0.0
ScanFolderOptions options = ScanFolderOptions.builder()
    .modelName("resnet50")
    .path("models")
    .allowFilePatterns(Arrays.asList("*.safetensors"))
    .build();
```

`models/*.safetensors` still matches only the files at the top of `models`. `*.safetensors` matches them at any depth.

## Glob syntax

Patterns are globs, as the `ScanFolderOptions` Javadoc describes, where v4.x turned them into regular expressions:

| | v4.x | v5.0.0 |
|---|---|---|
| `*` | any characters but `/` | unchanged |
| `**` | any characters | unchanged, and a `**/` that starts a folder also matches no folder: `weights/**/*.bin` matches `weights/model.bin` |
| `?` | any one character, `/` included | any one character but `/` |
| `{bin,pt}` | threw a `PatternSyntaxException` | either alternative |
| `[!a-z]` | a set holding `!` and `a`–`z` | any one character not in `a`–`z` |
| `+`, `$`, `(`, `)`, `\|`, `^` | regular-expression operators | the character itself |
| `\` | the character itself | makes the next character match itself, except on Windows |

A pattern that isn't a valid glob, such as a set that names `/` (`[a/b]`) or one that ends in a `\`, throws a `PatternSyntaxException` from `scanFolder`; the asynchronous `scanFolder` fails its future with it.

On Windows, matching ignores case, and `\` separates folders as `/` does, so patterns such as `C:\models\private\*` keep matching. There `\` can't escape a character: match a special character with a set such as `[{]`.

## Patterns whose meaning changed

For the folder `models`:

| Pattern | v4.x | v5.0.0 |
|---|---|---|
| allow `*.safetensors` | no file | every `.safetensors` file in `models`, at any depth |
| allow `weights/*.bin` | no file | the `.bin` files directly in `models/weights` |
| allow `weights/**/*.bin` | no file | the `.bin` files anywhere in `models/weights` |
| allow `models/weights/**/*.bin` | the `.bin` files in the folders inside `models/weights`, not in `models/weights` itself | the `.bin` files anywhere in `models/weights` |
| allow `{*.bin,*.json}` | threw a `PatternSyntaxException` | every `.bin` and `.json` file in `models`, at any depth |
| allow `models/a+b.bin` | `models/ab.bin`, `models/aab.bin` and so on, not `models/a+b.bin` | `models/a+b.bin` |
| ignore `*.onnx` | no file, and the defaults no longer applied | every `.onnx` file in `models`, at any depth, along with the defaults |
| ignore `private/*` | no file | the files directly in `models/private` |
| ignore `*/private/*` | the files directly in `models/private` | the files directly in a `private` folder one level inside `models`, such as `models/sub/private` |

These keep their meaning: `**/*.bin` (every `.bin` file at any depth), `models/weights/*.bin` and `models/*.safetensors`.

## Folder links

A folder that is a symbolic link is scanned. In v4.x the scan failed with no files to scan. Links to folders inside the scanned folder are still not followed, and links to files are still read as those files.

## Migration checklist

- [ ] Remove the copies of `ScanFolderOptions.DEFAULT_IGNORE_FILE_PATTERNS` from your ignore patterns, or leave them: they apply either way.
- [ ] Check that you don't need `.txt`, `.md` or `.lock` files, `.gitattributes` or `.git` contents in a folder scan, which no longer uploads them. `scanFile` still scans any file.
- [ ] Drop the folder's path from the start of your patterns, or keep it: both match.
- [ ] Rewrite patterns that relied on matching the folder's own path, such as `*/private/*` for `private` folders directly inside the scanned folder.
- [ ] Check patterns that use `?`, `[!...]`, `\` or a regular-expression character such as `+`, `$` or `|`.
