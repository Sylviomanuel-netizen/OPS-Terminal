package com.termux.app.tiles;

import android.os.FileObserver;
import java.io.File;
import java.io.IOException;

/** The only consumer is the visible activity. Never replay files left while it was stopped. */
public final class HyprObserver {
    private final OpsWorkspace workspace;
    private FileObserver observer;

    public HyprObserver(OpsWorkspace workspace) { this.workspace=workspace; }

    @SuppressWarnings("deprecation") // String constructor also supports API 24 through 28.
    public void start() {
        if (observer!=null) return;
        try {
            final File inbox=HyprEnvironment.inbox(workspace.getContext());
            observer=new FileObserver(inbox.getAbsolutePath(),FileObserver.CREATE) {
                @Override public void onEvent(int event,String name) {
                    if ((event & FileObserver.CREATE)==0 || HyprRequests.parse(name)==null) return;
                    workspace.post(() -> {
                        if (observer==this && workspace.isShown())
                            HyprRequests.accept(inbox,name,workspace::shellAction);
                    });
                }
            };
            observer.startWatching();
        } catch (IOException | SecurityException unavailable) {
            stop();
        }
    }

    public void stop() {
        FileObserver old=observer;
        observer=null;
        if (old!=null) old.stopWatching();
    }
}
