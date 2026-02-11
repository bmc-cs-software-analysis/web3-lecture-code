class Blockchain {
    private Block tail;  // Genesis block
    private Block curHead;
    private int size;    

    public Blockchain() {
        this.tail = new Block("Genesis");
        this.curHead = this.tail;
        this.size = 0;
    }

    public void append(String document) {
        Block b = new Block(document); 
        this.curHead.setNext(b);
        this.curHead = b;
        recalculateAll(); //needed for reverse blockchain
        size++;
    }

    public void recalculateAll() {
        Block cur = this.tail;

        while (true) {
            HashPointer hp = cur.getHashPointer();
            hp.setHash(hp.calculateHash());

            if (cur.getNext() == null) break;

            cur = cur.getNext();
        }
    }


    public void display() {
        Block cur = this.tail;
        while (cur != null) {
            System.out.println(cur);
            cur = cur.getNext();
        }
    }

    //verify no tamper        
    public boolean verify() {
        String currentHash = this.tail.getHashPointer().calculateHash();
        String expectedHash = this.tail.getHashPointer().getHash();
        if (!currentHash.equals(expectedHash)) {
            System.out.println(this.tail.getDocument() + " has incorrect hash " + currentHash + "\nExpected: " + expectedHash);
            return false;
        }

        return true;     
    }

    public void tamper(int blockNum) {
        Block cur = this.tail;
        for (int i=0; i<blockNum; i++) {
            cur = cur.getNext();
        }
        cur.setDocument("tampered!");
    }

    public static void main(String[] args) {
        Blockchain blockchain = new Blockchain();
        blockchain.append("Patent 1");
        blockchain.append("Patent 2");
        blockchain.append("Patent 3");
        blockchain.display();
        System.out.println();

        System.out.println(blockchain.verify());

        System.out.println("Tampering...");
        blockchain.tamper(2);
        System.out.println();
        blockchain.display();
        System.out.println(blockchain.verify());

    }
}
