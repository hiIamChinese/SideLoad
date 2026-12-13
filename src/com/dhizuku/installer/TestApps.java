package com.dhizuku.installer;

import android.content.Context;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;


final class TestApps {


    static final String[] VERSIONS = { "1.0", "2.0", "2.5", "3.0", "60.5" };

    private TestApps() { }


    static String extract(Context c, String version) {
        if (version == null) return null;
        File dir = new File(c.getCacheDir(), "testapps");
        if (!dir.exists()) dir.mkdirs();
        File out = new File(dir, "test_" + version + ".apk");

        if (out.exists() && out.length() > 0) return out.getAbsolutePath();
        try {
            InputStream in = c.getAssets().open("test/test_" + version + ".apk");
            FileOutputStream fo = new FileOutputStream(out);
            byte[] buf = new byte[16 * 1024];
            int n;
            while ((n = in.read(buf)) > 0) fo.write(buf, 0, n);
            fo.flush(); fo.close(); in.close();
            return out.getAbsolutePath();
        } catch (Throwable t) {
            android.util.Log.e("DziTest", "解出测试包失败 " + version + ": " + t);
            if (out.exists()) out.delete();
            return null;
        }
    }


    static final String PKG = "com.dhzuku.test";
}
