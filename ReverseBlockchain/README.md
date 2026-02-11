#Reverse Blockchain
Blockchain with each block pointing to the `next` block instead of the `previous` block.

The `recalculateAll` method is needed to update the hashes of the entire chain
when a new block is added. This functionality is not necessary in a traditional
blockchain that points to the previous block.
