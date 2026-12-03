package com.hiddenlayer.api.lib;

import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Collectors;

/**
 * A folder-scan file pattern in the glob syntax that {@link ScanFolderOptions} describes, matched against a file's path
 * inside the scanned folder. A pattern without a {@code /} is matched against the path's last name.
 */
final class FilePattern {
    private static final String REGEX_METACHARACTERS = "\\^$.|?*+()[]{}";

    private final Pattern regex;

    private final boolean isNameOnly;

    private final char separator;

    private FilePattern(Pattern regex, boolean isNameOnly, char separator) {
        this.regex = regex;
        this.isNameOnly = isNameOnly;
        this.separator = separator;
    }

    /**
     * Compiles patterns for the files under {@code folder}, the folder's path as the caller gave it.
     *
     * @throws PatternSyntaxException if a pattern isn't a valid glob
     */
    static List<FilePattern> compileAll(List<String> globs, Path folder) {
        char separator = folder.getFileSystem().getSeparator().charAt(0);
        return globs.stream()
                .map(glob -> compile(glob, separator, folder.toString()))
                .collect(Collectors.toList());
    }

    /**
     * Compiles a pattern for paths whose folders are separated by {@code separator}.
     *
     * @throws PatternSyntaxException if the pattern isn't a valid glob
     */
    static FilePattern compile(String glob, char separator) {
        return compile(glob, separator, "");
    }

    /**
     * Compiles a pattern for paths inside {@code folder}, whose folders are separated by {@code separator}.
     *
     * @throws PatternSyntaxException if the pattern isn't a valid glob
     */
    static FilePattern compile(String glob, char separator, String folder) {
        boolean isWindows = separator == '\\';
        // As in Python's fnmatch, \ separates folders on Windows, so 3.0.0 patterns such as C:\models\* still match.
        String pattern = isWindows ? glob.replace('\\', '/') : glob;
        String folderPrefix = folderPrefix(isWindows ? folder.replace('\\', '/') : folder);
        // 3.0.0 matched the path from the folder as given, so a pattern that starts with it still matches. Matching
        // only inside the folder keeps other patterns from matching the folder's own path or the folders above it.
        boolean startsWithFolder =
                !folderPrefix.isEmpty() && pattern.regionMatches(isWindows, 0, folderPrefix, 0, folderPrefix.length());
        if (startsWithFolder) {
            pattern = pattern.substring(folderPrefix.length());
        }
        boolean isNameOnly = !startsWithFolder && pattern.indexOf('/') < 0;
        int flags = Pattern.DOTALL | (isWindows ? Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE : 0);
        return new FilePattern(Pattern.compile(toRegex(pattern), flags), isNameOnly, separator);
    }

    private static String folderPrefix(String folder) {
        return folder.isEmpty() || folder.endsWith("/") ? folder : folder + "/";
    }

    boolean matches(Path path) {
        return matches(path.toString());
    }

    boolean matches(String path) {
        String withSlashes = path.replace(separator, '/');
        String subject = isNameOnly ? withSlashes.substring(withSlashes.lastIndexOf('/') + 1) : withSlashes;
        return regex.matcher(subject).matches();
    }

    // The JDK's glob, except that a **/ starting a folder also matches no folder, as in minimatch, and braces nest.
    // Translating it to one regex keeps a pattern with many **/ as cheap to compile as any other.
    private static String toRegex(String glob) {
        StringBuilder regex = new StringBuilder();
        // For each open brace group, whether it starts a folder, so that each of its alternatives does too.
        Deque<Boolean> groupsStartFolder = new ArrayDeque<>();
        boolean startsFolder = true;
        boolean followsFolderGlobstar = false;
        for (int i = 0; i < glob.length(); i++) {
            char c = glob.charAt(i);
            boolean nextStartsFolder = false;
            boolean nextFollowsFolderGlobstar = false;
            if (c == '\\') {
                if (++i == glob.length()) {
                    throw new PatternSyntaxException("No character to escape", glob, i - 1);
                }
                appendLiteral(regex, glob.charAt(i));
            } else if (c == '/') {
                regex.append('/');
                nextStartsFolder = true;
            } else if (c == '*' && charAt(glob, i + 1) == '*') {
                if (startsFolder && charAt(glob, i + 2) == '/') {
                    // Whole folders at a time, once per run of **/: since Java 9 a greedy group loop doesn't retry
                    // positions it has failed at. Java 8 lacks that, so **/ between other folders can backtrack there.
                    if (!followsFolderGlobstar) {
                        regex.append("(?:[^/]*+/)*");
                    }
                    i += 2;
                    nextStartsFolder = true;
                    nextFollowsFolderGlobstar = true;
                } else {
                    regex.append(".*");
                    i++;
                }
            } else if (c == '*') {
                regex.append("[^/]*");
            } else if (c == '?') {
                regex.append("[^/]");
            } else if (c == '[') {
                i = appendCharacterClass(glob, i, regex);
            } else if (c == '{') {
                regex.append("(?:");
                groupsStartFolder.push(startsFolder);
                nextStartsFolder = startsFolder;
            } else if (c == ',' && !groupsStartFolder.isEmpty()) {
                regex.append('|');
                nextStartsFolder = groupsStartFolder.peek();
            } else if (c == '}' && !groupsStartFolder.isEmpty()) {
                regex.append(')');
                groupsStartFolder.pop();
            } else {
                appendLiteral(regex, c);
            }
            startsFolder = nextStartsFolder;
            followsFolderGlobstar = nextFollowsFolderGlobstar;
        }
        if (!groupsStartFolder.isEmpty()) {
            throw new PatternSyntaxException("Missing '}'", glob, glob.length() - 1);
        }
        return regex.toString();
    }

    // [abc], [a-z] and [!a-z] match one character other than /. A ] right after [ or [! is a member, as in fnmatch.
    private static int appendCharacterClass(String glob, int open, StringBuilder regex) {
        int first = open + 1;
        boolean isNegated = charAt(glob, first) == '!';
        if (isNegated) {
            first++;
        }
        int close = glob.indexOf(']', first + 1);
        if (close < 0) {
            throw new PatternSyntaxException("Missing ']'", glob, open);
        }
        String members = glob.substring(first, close);
        if (members.indexOf('/') >= 0) {
            throw new PatternSyntaxException("A character class can't match '/'", glob, open);
        }
        regex.append("[[^/]&&[").append(isNegated ? "^" : "");
        for (char member : members.toCharArray()) {
            if ("\\[]&^".indexOf(member) >= 0) {
                regex.append('\\');
            }
            regex.append(member);
        }
        regex.append("]]");
        return close;
    }

    private static void appendLiteral(StringBuilder regex, char c) {
        if (REGEX_METACHARACTERS.indexOf(c) >= 0) {
            regex.append('\\');
        }
        regex.append(c);
    }

    private static char charAt(String glob, int index) {
        return index < glob.length() ? glob.charAt(index) : '\0';
    }
}
