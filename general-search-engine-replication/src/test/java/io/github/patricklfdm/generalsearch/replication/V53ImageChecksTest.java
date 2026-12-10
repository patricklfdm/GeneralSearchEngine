package io.github.patricklfdm.generalsearch.replication;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static io.github.patricklfdm.generalsearch.replication.MembershipBasisSources.FileIdentity;
import static org.junit.jupiter.api.Assertions.*;

class V53ImageChecksTest {
    @TempDir Path temp;
    private record Copy(Path path, FileIdentity expected) {}

    private List<Copy> copies(byte[] bytes, int count) throws IOException {
        String digest = MembershipFormat.hash(bytes);
        var result = new ArrayList<Copy>();
        for (int i = 0; i < count; i++) {
            var file = Files.createTempDirectory(temp, "generation-").resolve(digest + ".image");
            Files.write(file, bytes);
            result.add(new Copy(file, MembershipBasisSources.inspect(file, bytes.length, digest)));
        }
        return result;
    }

    private static void verify(List<Copy> copies) throws IOException {
        MembershipImageChecks.verify(checks -> {
            for (var copy : copies) checks.check(copy.path, copy.expected, "original inode changed");
        });
    }

    @Test void authenticatesEveryOriginalIncludingOddCopiesAndPartialBlocks() throws IOException {
        for (int size : List.of(65535, 65536, 131079)) {
            byte[] expected = new byte[size];
            new Random(size).nextBytes(expected);
            var copies = copies(expected, 3);
            verify(copies);
            for (var copy : copies) {
                for (int offset : List.of(0, size / 2, size - 1)) {
                    byte[] changed = expected.clone();
                    changed[offset] ^= 1;
                    Files.write(copy.path, changed);
                    assertThrows(IllegalArgumentException.class, () -> verify(copies));
                    Files.write(copy.path, expected);
                }
            }
            verify(copies);
        }
    }

    @Test void rejectsIdenticalCorruptionInBothCopiesAndIncorrectLength() throws IOException {
        byte[] bytes = new byte[65537];
        var copies = copies(bytes, 2);
        bytes[65536] = 1;
        for (var copy : copies) Files.write(copy.path, bytes);
        assertThrows(IllegalArgumentException.class, () -> verify(copies));
        bytes[65536] = 0;
        for (var copy : copies) Files.write(copy.path, bytes);
        for (var copy : copies) {
            Files.write(copy.path, new byte[]{0}, StandardOpenOption.APPEND);
            assertThrows(IllegalArgumentException.class, () -> verify(copies));
            Files.write(copy.path, new byte[65536]);
            assertThrows(IllegalArgumentException.class, () -> verify(copies));
            Files.write(copy.path, bytes);
        }
        verify(copies);
    }

    @Test void rejectsByteIdenticalReplacementAndReleasesEachDescriptorOnFailure() throws IOException {
        var copies = copies(new byte[65536], 2);
        for (var copy : copies) {
            Path original = copy.path.resolveSibling("original");
            Files.move(copy.path, original);
            Files.copy(original, copy.path);
            assertThrows(IllegalArgumentException.class, () -> verify(copies));
            Files.write(copy.path, new byte[0]);
            try (var owner = MembershipFileAccess.own(copy.path, false, false, channel -> {})) {
                assertTrue(owner.lock().isValid());
            }
            Files.move(original, copy.path, StandardCopyOption.REPLACE_EXISTING);
        }
        var borrowed = copies.getFirst().path;
        Files.write(borrowed, new byte[0]);
        try (var owner = MembershipFileAccess.own(borrowed, false, false, channel -> {})) {
            AdmissionPaths.write(owner.channel(), new byte[65536]);
            verify(copies);
            assertTrue(owner.lock().isValid());
        }
    }
}
