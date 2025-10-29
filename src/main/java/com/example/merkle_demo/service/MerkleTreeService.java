package com.example.merkle_demo.service;

import org.springframework.stereotype.Service;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class MerkleTreeService {

    public String generateMerkelRoot(List<String> transactions) {
        if (transactions == null || transactions.isEmpty()) {
            return "";
        }

        List<String> currentLevel = hashTransactions(transactions);

        while (currentLevel.size() > 1) {
            currentLevel = buildNextLevel(currentLevel);
        }

        return currentLevel.get(0);
    }

    public boolean verifyTransactions(List<String> original, List<String> modified) {
        String originalRoot = generateMerkelRoot(original);
        String modifiedRoot = generateMerkelRoot(modified);
        return Objects.equals(originalRoot, modifiedRoot);
    }


    private List<String> hashTransactions(List<String> transactions) {
        List<String> hashed = new ArrayList<>();
        for (String tx : transactions) {
            hashed.add(applySHA256(tx));
        }
        return hashed;
    }

    private List<String> buildNextLevel(List<String> currentLevel) {
        List<String> nextLevel = new ArrayList<>();
        for (int i = 0; i < currentLevel.size(); i += 2) {
            String left = currentLevel.get(i);
            String right = (i + 1 < currentLevel.size()) ? currentLevel.get(i + 1) : left;
            nextLevel.add(applySHA256(left + right));
        }
        return nextLevel;
    }


    public static class ProofNode {
        public String hash;
        public boolean isLeft;

        public ProofNode(String hash, boolean isLeft) {
            this.hash = hash;
            this.isLeft = isLeft;
        }
    }


    public List<ProofNode> generateMerkleProof(String targetTx, List<String> transactions) {
        List<String> currentLevel = hashTransactions(transactions);
        List<ProofNode> proof = new ArrayList<>();

        String targetHash = applySHA256(targetTx);
        int index = currentLevel.indexOf(targetHash);
        if (index == -1) {
            return proof;
        }

        while (currentLevel.size() > 1) {
            List<String> nextLevel = new ArrayList<>();

            for (int i = 0; i < currentLevel.size(); i += 2) {
                String left = currentLevel.get(i);
                String right = (i + 1 < currentLevel.size()) ? currentLevel.get(i + 1) : left;
                String parent = applySHA256(left + right);
                nextLevel.add(parent);

          
                if (i == index || i + 1 == index) {
                    boolean isLeft = (i == index);
                    proof.add(new ProofNode(isLeft ? right : left, isLeft));
                    index = nextLevel.size() - 1;
                }
            }

            currentLevel = nextLevel;
        }

        return proof;
    }


    public boolean verifyMerkleProof(String transaction, List<ProofNode> proof, String merkleRoot) {
        if (proof == null || proof.isEmpty()) return false;

        String hash = applySHA256(transaction);

        for (ProofNode node : proof) {
            if (node.isLeft) {
                hash = applySHA256(hash + node.hash);
            } else {
                hash = applySHA256(node.hash + hash);
            }
        }

        return hash.equals(merkleRoot);
    }


    private String applySHA256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes("UTF-8"));
            StringBuilder hexString = new StringBuilder();

            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }

            return hexString.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
