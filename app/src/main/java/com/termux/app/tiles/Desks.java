package com.termux.app.tiles;

import java.util.ArrayList;
import java.util.List;

/** Session handles stay owned by the service. A desk just groups them in display order. */
final class Desks {
    static final int COUNT = 3;
    final ArrayList<ArrayList<String>> groups = new ArrayList<>();
    final String[] last = new String[COUNT];
    int current;
    int adding = -1;

    Desks() {
        for (int i = 0; i < COUNT; ++i) groups.add(new ArrayList<>());
    }

    ArrayList<String> order() { return groups.get(current); }
    int index(String id) {
        for (int i = 0; i < COUNT; ++i) if (groups.get(i).contains(id)) return i;
        return -1;
    }

    void sync(List<String> live) {
        ArrayList<String> rest = new ArrayList<>(live);
        for (int i = 0; i < COUNT; i++) {
            ArrayList<String> list = groups.get(i);
            for (int j = 0; j < list.size();) {
                if (rest.remove(list.get(j))) ++j;
                else list.remove(j);
            }
            if (!list.contains(last[i])) last[i] = null;
        }
        groups.get(adding < 0 ? current : adding).addAll(rest);
    }

    String remembered(int slot) {
        ArrayList<String> list = groups.get(slot);
        if (list.isEmpty()) return null;
        return list.contains(last[slot]) ? last[slot] : list.get(0);
    }

    boolean select(String id) {
        int slot = index(id);
        if (slot < 0) return false;
        boolean switched = current != slot;
        current = slot;
        last[slot] = id;
        return switched;
    }

    boolean move(String id, int slot) {
        if (slot < 0 || slot >= COUNT || slot == current || !order().remove(id)) return false;
        if (id.equals(last[current])) last[current] = null;
        groups.get(slot).add(id);
        select(id);
        return true;
    }

    int mask() {
        int mask = 0;
        for (int i = 0; i < COUNT; i++) if (!groups.get(i).isEmpty()) mask |= 1 << i;
        return mask;
    }
}
