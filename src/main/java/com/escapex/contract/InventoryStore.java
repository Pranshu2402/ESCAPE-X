package com.escapex.contract;

/** Member 3's inventory implements this so the engine can save and restore it. */
public interface InventoryStore {
    String toJson();
    void loadFromJson(String json);

    /** Placeholder until Member 3's inventory is plugged in. */
    InventoryStore NONE = new InventoryStore() {
        @Override public String toJson() { return "[]"; }
        @Override public void loadFromJson(String json) { }
    };
}