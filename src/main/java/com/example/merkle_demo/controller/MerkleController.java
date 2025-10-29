package com.example.merkle_demo.controller;

import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

import com.example.merkle_demo.service.MerkleTreeService;
import com.example.merkle_demo.service.MerkleTreeService.ProofNode;

@RestController
@RequestMapping("/api/merkle")
public class MerkleController {

    private final MerkleTreeService merkleTreeService;

    public MerkleController(MerkleTreeService merkleTreeService) {
        this.merkleTreeService = merkleTreeService;
    }


    @PostMapping("/root")
    public Map<String, String> generateMerkelRoot(@RequestBody List<String> transactions) {
        String root = merkleTreeService.generateMerkelRoot(transactions);
        return Map.of("merkleRoot", root);
    }

    @PostMapping("/verify")
    public boolean verifyTransactions(@RequestBody VerifyRequest request) {
        return merkleTreeService.verifyTransactions(request.getOriginal(), request.getModified());
    }

    @PostMapping("/check")
    public Map<String, Boolean> checkTransactionExists(@RequestBody CheckRequest request) {
        String merkleRoot = merkleTreeService.generateMerkelRoot(request.getTransactions());

 
        List<ProofNode> proof = merkleTreeService.generateMerkleProof(request.getTransaction(), request.getTransactions());

  
        if (proof.isEmpty()) {
            return Map.of("exists", false);
        }


        boolean exists = merkleTreeService.verifyMerkleProof(
                request.getTransaction(),
                proof,
                merkleRoot
        );

        return Map.of("exists", exists);
    }

 

    public static class VerifyRequest {
        private List<String> original;
        private List<String> modified;

        public List<String> getOriginal() {
            return original;
        }

        public void setOriginal(List<String> original) {
            this.original = original;
        }

        public List<String> getModified() {
            return modified;
        }

        public void setModified(List<String> modified) {
            this.modified = modified;
        }
    }

    public static class CheckRequest {
        private String transaction;
        private List<String> transactions;

        public String getTransaction() {
            return transaction;
        }

        public void setTransaction(String transaction) {
            this.transaction = transaction;
        }

        public List<String> getTransactions() {
            return transactions;
        }

        public void setTransactions(List<String> transactions) {
            this.transactions = transactions;
        }
    }
}
