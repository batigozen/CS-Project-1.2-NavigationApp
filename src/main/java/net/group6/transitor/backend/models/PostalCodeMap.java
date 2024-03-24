package net.group6.transitor.backend.models;

import java.util.LinkedHashMap;
import java.util.Objects;

/**
 * PostalCodeMap
 * 
 * A PostalCodeMap is a linked hash map of postal codes
 * The postal codes are inserted in the map in order.
 * 
 * @see PostCode
 */
public class PostalCodeMap extends LinkedHashMap<String, PostCode> {
    private static final long serialVersionUID = 1L;

    public PostalCodeMap() {
        super();
    }

    public void addPostCode(PostCode postCode) {
        this.put(postCode.getPostalCode(), postCode);
    }

    public PostCode getPostCode(String postalCode) {
        return this.get(postalCode);
    }

    public boolean containsPostCode(String postalCode) {
        return this.containsKey(postalCode);
    }

    public void removePostCode(String postalCode) {
        this.remove(postalCode);
    }

    public boolean isEmpty() {
        return this.size() == 0;
    }

    public void clear() {
        this.clear();
    }

    public String[] getPostCodes() {
        return this.keySet().toArray(new String[this.size()]);
    }

    public PostCode[] getPostCodeArray() {
        return this.values().toArray(new PostCode[this.size()]);
    }

    public String[][] getDataArray() {
        return this.values().stream().map(PostCode::getDataArray).toArray(String[][]::new);
    }

    public String toString() {
        String result = "";
        for (PostCode postCode : this.values()) {
            result += postCode.toString() + "\n";
        }
        return result;
    }

    public boolean equals(Object obj) {
        if (obj == this) {
            return true;
        }
        if (obj == null || obj.getClass() != this.getClass()) {
            return false;
        }
        PostalCodeMap other = (PostalCodeMap) obj;
        return this.equals(other);
    }

    @Override
    public int hashCode() {
        // Example hash code implementation, modify according to your needs
        return Objects.hash(super.hashCode());
    }
}
