package org.commonmods.guidepane;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

final class Bookmarks {
    private final Path file;
    private final Set<Guide> entries = new LinkedHashSet<>();

    Bookmarks(Path directory) throws IOException {
        file = directory.resolve("bookmarks.txt");
        if (Files.isSymbolicLink(directory) || Files.isSymbolicLink(file)) {
            throw new IOException("Linked bookmark storage is unsupported");
        }
        if (Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) {
            if (Files.size(file) > 4096) throw new IOException("Bookmark file is too large");
            for (String route : Files.readAllLines(file)) Guide.fromRoute(route).ifPresent(entries::add);
        }
    }

    Set<Guide> entries() {
        return Collections.unmodifiableSet(entries);
    }

    void toggle(Guide guide) throws IOException {
        var next = new LinkedHashSet<>(entries);
        if (!next.remove(guide)) next.add(guide);
        Files.createDirectories(file.getParent());
        var temp = Files.createTempFile(file.getParent(), ".bookmarks-", ".tmp");
        try {
            Files.write(temp, next.stream().map(Guide::route).toList());
            Files.move(temp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            entries.clear();
            entries.addAll(next);
        } finally {
            Files.deleteIfExists(temp);
        }
    }
}
