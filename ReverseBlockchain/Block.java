import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

class Block {
    private String document;
    private String timestamp;
    private HashPointer hp;  // Hash pointer to next block!
    
    /**
     * Constructor - creates a new block
     * 
     * @param document The data to store in this block
     * @param previousBlock The previous block in the chain (null for genesis block)
     */
    public Block(String document) {
        this.document = document;
        this.timestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        this.hp = new HashPointer(this, null);  // Create hash pointer
    }

    public void setNext(Block b) {
        this.hp.setNext(b); 
    }

    public String getDocument() { 
        return document; 
    }
    
    public String getTimestamp() { 
        return timestamp; 
    }
    
    public HashPointer getHashPointer() { 
        return hp; 
    }
    
    public Block getNext() {
        return hp.dereference();
    }
    
    public void setDocument(String document) { 
        this.document = document; 
    }

    @Override
    public String toString() {
        return String.format(
            "Document: %s\n" +
            "Timestamp: %s\n" +
            "Hash Pointer: %s\n",
            ((document != null) ? document.substring(0, Math.min(50, document.length())) : "null"), 
            ((timestamp != null) ? timestamp : "null"),
            ((hp != null) ? hp : "null")
        );
    }
}
