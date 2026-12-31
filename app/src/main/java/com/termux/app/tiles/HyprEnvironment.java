package com.termux.app.tiles;

import android.content.Context;
import androidx.annotation.NonNull;
import com.termux.R;
import com.termux.shared.shell.TermuxShellEnvironmentClient;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;

/** Add the UI client after the normal Termux binaries, only for local login sessions. */
public final class HyprEnvironment extends TermuxShellEnvironmentClient {
    private static File directory(File parent,String name) throws IOException {
        File dir=new File(parent,name);
        if ((!dir.isDirectory() && !dir.mkdir()) || !dir.equals(dir.getCanonicalFile()))
            throw new IOException("Private UI directory unavailable");
        return dir;
    }

    private static File root(Context app) throws IOException {
        return directory(app.getFilesDir().getCanonicalFile(),".ops-hypr-v2");
    }

    static File inbox(Context app) throws IOException { return directory(root(app),"inbox"); }

    private static byte[] read(InputStream in) throws IOException {
        try (InputStream stream=in; ByteArrayOutputStream bytes=new ByteArrayOutputStream()) {
            byte[] block=new byte[2048];
            int n;
            while ((n=stream.read(block))!=-1) {
                if (bytes.size()+n>16384) throw new IOException("Unexpected command size");
                bytes.write(block,0,n);
            }
            return bytes.toByteArray();
        }
    }

    private static synchronized File prepare(Context app) throws IOException {
        File file=new File(directory(root(app),"bin"),"hypr");
        byte[] script=read(app.getResources().openRawResource(R.raw.ops_hypr));
        if (file.createNewFile()) {
            try (FileOutputStream out=new FileOutputStream(file)) {
                out.write(script);
            }
            if (!file.setExecutable(true,true)) throw new IOException("Command unavailable");
        }
        if (!file.isFile() || !file.equals(file.getCanonicalFile()) || !file.canExecute()
                || !Arrays.equals(script,read(new FileInputStream(file))))
            throw new IOException("Existing command preserved");
        return file;
    }

    @NonNull @Override public String[] buildEnvironment(Context context,boolean failSafe,String cwd) {
        String[] normal=super.buildEnvironment(context,failSafe,cwd);
        if (failSafe) return normal;
        try {
            File applet=prepare(context);
            String[] env=Arrays.copyOf(normal,normal.length+1);
            env[normal.length]="OPS_HYPR="+applet.getAbsolutePath();
            for (int i=0;i<normal.length;i++) {
                if (normal[i].startsWith("PATH=")) env[i]=normal[i]+":"+applet.getParent();
            }
            return env;
        } catch (IOException | SecurityException unavailable) {
            // Never prevent a shell from opening or replace a pre-existing file.
            return normal;
        }
    }
}
