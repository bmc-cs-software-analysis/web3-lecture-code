import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

class HashPointer {
    private Block cur;        // The pointer part - reference to a Block object
    private Block next;
    private String hash;        // The hash part - cryptographic hash of the block

    public HashPointer(Block cur, Block next) {
        this.cur = cur;
        this.next = next;
        this.hash = calculateHash();
    }

    /**
     * Calculate the SHA-256 hash of this block's contents
     * 
     * The hash is computed from:
     *   - The document content
     *   - The timestamp
     *   - The hash of the previous block (from the hash pointer)
     * 
     * This creates a chain: changing any block changes all subsequent hashes
     * 
     * @return The SHA-256 hash as a hexadecimal string
     */
    public String calculateHash() {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            // Combine all block data
            String input;
            if (this.next == null) {
                input = cur.getDocument() + cur.getTimestamp();
            } else {
                input = cur.getDocument() + cur.getTimestamp() + next.getHashPointer().calculateHash();
            }

            byte[] hashBytes = digest.digest(input.getBytes());

            // Convert byte array to hexadecimal string
            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    public Block dereference() {
        return next;
    }

    public String getHash() {
        return hash;
    }

    public Block getCur() {
        return cur;
    }

    public void setHash(String h) {
        this.hash = h;
    }

    public void setNext(Block b) {
        this.next = b;
    }

    @Override
    public String toString() {
        return String.format("HashPointer[block=%s, hash=%s...]", 
                (next != null) ? "@" + Integer.toHexString(next.hashCode()) : "null",
                (hash != null) ? hash.substring(0, Math.min(16, hash.length())) : "null");
    }
}
