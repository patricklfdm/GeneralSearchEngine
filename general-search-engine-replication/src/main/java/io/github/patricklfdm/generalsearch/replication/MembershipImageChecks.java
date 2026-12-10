package io.github.patricklfdm.generalsearch.replication;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.Map;

import static io.github.patricklfdm.generalsearch.replication.MembershipBasisSources.FileIdentity;
import static io.github.patricklfdm.generalsearch.replication.MembershipBasisSources.inspect;
import static io.github.patricklfdm.generalsearch.replication.MembershipBasisSources.key;
import static io.github.patricklfdm.generalsearch.replication.MembershipValidation.require;

/** Physical file checks within a single read-only inventory walk. Equal application
 * images can share the digest computation if both actual descriptors supply exactly
 * the same bytes for every block. Each file keeps its own original inode binding. */
final class MembershipImageChecks {
    private static final int BLOCK = 65536;
    private record Member(Path path, FileIdentity expected, String inodeError) {
        void inspectAlone() throws IOException {
            require(expected.equals(inspect(path, expected.bytes(), expected.digest())), inodeError);
        }
    }
    @FunctionalInterface interface Inventory {
        void inspect(MembershipImageChecks checks) throws IOException;
    }

    private final Map<String,Member> unmatched = new HashMap<>();
    private MembershipImageChecks() {}

    static void verify(Inventory inventory) throws IOException {
        var checks = new MembershipImageChecks();
        inventory.inspect(checks);
        for (var member : checks.unmatched.values()) member.inspectAlone();
    }

    void check(Path path, FileIdentity expected, String inodeError) throws IOException {
        var member = new Member(path, expected, inodeError);
        if (expected.bytes() < BLOCK || !path.getFileName().toString().equals(expected.digest() + ".image")) {
            member.inspectAlone();
            return;
        }
        var first = unmatched.remove(expected.digest());
        if (first == null) unmatched.put(expected.digest(), member);
        else inspectBoth(first, member);
    }

    private static void inspectBoth(Member first, Member second) throws IOException {
        long size = first.expected.bytes();
        require(size == second.expected.bytes(), "retained source file length");
        MessageDigest sha;
        try { sha = MessageDigest.getInstance("SHA-256"); }
        catch (NoSuchAlgorithmException error) { throw new AssertionError(error); }
        try (var left = MembershipFileAccess.open(first.path, StandardOpenOption.READ, LinkOption.NOFOLLOW_LINKS);
             var right = MembershipFileAccess.open(second.path, StandardOpenOption.READ, LinkOption.NOFOLLOW_LINKS)) {
            require(first.expected.key().equals(MembershipFileAccess.key(left)), first.inodeError);
            require(second.expected.key().equals(MembershipFileAccess.key(right)), second.inodeError);
            require(left.size() == size && right.size() == size, "retained source file length");
            var a = ByteBuffer.allocate(BLOCK);
            var b = ByteBuffer.allocate(BLOCK);
            for (long remaining = size; remaining > 0; ) {
                int count = (int)Math.min(remaining, BLOCK);
                readBlock(left, a, count);
                readBlock(right, b, count);
                require(a.equals(b), "retained source file integrity");
                sha.update(a);
                remaining -= count;
            }
            require(left.read(a.clear()) == -1 && right.read(b.clear()) == -1, "retained source grew");
        }
        require(first.expected.digest().equals(HexFormat.of().formatHex(sha.digest())), "retained source file integrity");
        require(first.expected.key().equals(key(first.path)), first.inodeError);
        require(second.expected.key().equals(key(second.path)), second.inodeError);
    }

    private static void readBlock(FileChannel file, ByteBuffer buffer, int count) throws IOException {
        buffer.clear().limit(count);
        while (buffer.hasRemaining()) require(file.read(buffer) > 0, "retained source file length");
        buffer.flip();
    }
}
