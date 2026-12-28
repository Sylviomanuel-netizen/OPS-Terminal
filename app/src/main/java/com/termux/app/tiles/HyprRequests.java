package com.termux.app.tiles;

import java.io.File;
import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Private, single-use UI requests. No request content is opened, parsed as code or executed. */
final class HyprRequests {
    private static final Pattern COMMAND = Pattern.compile(
        "q-(on|off|status|stack|columns|master|dwindle|float|style)-[A-Za-z0-9]{10}");
    private static final String[] LAYOUTS = { "stack", "columns", "master", "dwindle", "float" };

    interface Action { String apply(String command); }

    static int mode(String action) {
        for (int i=0; i<LAYOUTS.length; ++i)
            if (LAYOUTS[i].equals(action)) return i;
        return -1;
    }

    static String state(boolean enabled, int layout) {
        return enabled ? LAYOUTS[layout] : "classic";
    }

    static String parse(String name) {
        if (name == null || name.length()>24) return null;
        Matcher m=COMMAND.matcher(name);
        return m.matches() ? m.group(1) : null;
    }

    static void accept(File inbox, String name, Action target) {
        String action=parse(name);
        if (action==null) return;
        File from=new File(inbox,name);
        File claim=new File(inbox,"pending-"+name);
        try {
            // Claim atomically so duplicate or cancelled events cannot apply the command twice.
            if (!from.isDirectory() || !from.getCanonicalFile().equals(from)
                    || claim.exists() || !from.renameTo(claim)) return;
            String reply=target.apply(action);
            if (mode(reply)<0 && !"classic".equals(reply) && !"style".equals(reply)) reply="busy";
            File to=new File(inbox,"r-"+name+"-"+reply);
            if (to.exists() || !claim.renameTo(to)) {
                // This directory is always an empty, uniquely claimed request.
                if (claim.isDirectory()) claim.delete();
            }
        } catch (IOException | SecurityException unavailable) {
            // The caller will time out. Never launch a command or replay a request.
        }
    }
    private HyprRequests() {}
}
