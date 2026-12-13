package com.dhizuku.installer;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Binder;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteException;


final class Zuku {

    static final String PKG = "com.rosan.dhizuku";
    static final String PROVIDER = "com.rosan.dhizuku.server.provider";
    static final String ACTION_REQUEST = "com.rosan.dhizuku.action.request.permission";
    static final String DESC = "com.rosan.dhizuku.aidl.IDhizuku";


    static volatile IBinder dhizuku;
    private static Context app;

    private Zuku() { }

    static void init(Context c) {
        if (app == null && c != null) app = c.getApplicationContext();
    }


    static synchronized boolean connect(Context c) {
        init(c);
        if (dhizuku != null && dhizuku.pingBinder()) return true;
        try {
            Uri uri = new Uri.Builder().scheme("content").authority(PROVIDER).build();
            Bundle in = new Bundle();
            in.putBinder("client", new ClientBinder());
            Bundle out = c.getContentResolver().call(uri, "client", null, in);
            if (out == null) return false;
            IBinder b = out.getBinder("dhizuku_binder");
            if (b == null) return false;
            dhizuku = b;
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    static IBinder binderOrThrow() {
        IBinder b = dhizuku;
        if (b == null || !b.pingBinder()) throw new IllegalStateException("Dhizuku 通道未建立");
        return b;
    }


    static boolean isGranted() {
        try {
            IBinder b = binderOrThrow();
            Parcel d = Parcel.obtain();
            Parcel r = Parcel.obtain();
            try {
                d.writeInterfaceToken(DESC);
                b.transact(3, d, r, 0);
                r.readException();
                return r.readInt() != 0;
            } finally { r.recycle(); d.recycle(); }
        } catch (Throwable t) {
            return false;
        }
    }


    static boolean requestPermission(Context c) {
        try {
            init(c);
            if (!connect(c)) return false;
            final Object lock = new Object();
            final boolean[] done = new boolean[1];
            Bundle b = new Bundle();
            b.putInt("uid", c.getApplicationInfo().uid);
            b.putBinder("request_permission_binder", new Binder() {
                protected boolean onTransact(int code, Parcel data, Parcel reply, int flags)
                        throws RemoteException {
                    if (code == 1) {
                        data.enforceInterface("com.rosan.dhizuku.aidl.IDhizukuRequestPermissionListener");
                        data.readInt();
                        synchronized (lock) { done[0] = true; lock.notifyAll(); }
                        return true;
                    }
                    return super.onTransact(code, data, reply, flags);
                }
            });
            Intent i = new Intent(ACTION_REQUEST);
            i.putExtra("bundle", b);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            c.startActivity(i);

            long deadline = System.currentTimeMillis() + 60000L;
            synchronized (lock) {
                while (!done[0] && System.currentTimeMillis() < deadline) {
                    try { lock.wait(500L); } catch (InterruptedException ignored) { }
                }
            }
            return isGranted();
        } catch (Throwable t) {
            return false;
        }
    }


    static IBinder wrap(IBinder orig) {
        return new Proxy(orig);
    }


    static Object devicePolicyManager(Context c) throws Exception {
        if (!isGranted()) throw new SecurityException("Dhizuku 未授权");
        Object dpm = c.createPackageContext(PKG, 2).getSystemService("device_policy");
        java.lang.reflect.Field f = dpm.getClass().getDeclaredField("mService");
        f.setAccessible(true);
        Object svc = f.get(dpm);
        IBinder raw = (IBinder) svc.getClass().getMethod("asBinder").invoke(svc);
        Class<?> stub = Class.forName("android.app.admin.IDevicePolicyManager$Stub");
        Object proxy = stub.getMethod("asInterface", IBinder.class).invoke(null, wrap(raw));
        f.set(dpm, proxy);
        return dpm;
    }


    static android.content.ComponentName admin() {
        return new android.content.ComponentName(PKG, "com.rosan.dhizuku.server.DhizukuDAReceiver");
    }

    static String describe(Context c) {
        init(c);
        if (!connect(c)) return "未连接（Dhizuku 未安装或未激活）";
        return isGranted() ? "已授权（可走 DeviceOwner）" : "已连接，未授权（需在 App 内点申请）";
    }


    static String selftest(Context c) {
        StringBuilder sb = new StringBuilder();
        init(c);
        sb.append("① connect: ").append(connect(c) ? "OK" : "FAIL").append('\n');
        sb.append("② isGranted: ").append(isGranted()).append('\n');
        try {
            Class<?> stub = Class.forName("android.app.admin.IDevicePolicyManager$Stub");
            sb.append("③ IDPM$Stub: ").append("OK ").append(stub.getName()).append('\n');
            try {
                java.lang.reflect.Method m = stub.getMethod("asInterface", IBinder.class);
                sb.append("④ asInterface: ").append("OK ").append(m).append('\n');
            } catch (Throwable t) {
                sb.append("④ asInterface: ").append(err(t)).append('\n');
            }
        } catch (Throwable t) {
            sb.append("③ IDPM$Stub: ").append(err(t)).append('\n');
        }
        try {
            Object dpm = c.createPackageContext(PKG, 2).getSystemService("device_policy");
            java.lang.reflect.Field f = dpm.getClass().getDeclaredField("mService");
            f.setAccessible(true);
            Object svc = f.get(dpm);
            sb.append("⑤ mService: ").append(svc == null ? "null" : svc.getClass().getName()).append('\n');
            IBinder raw = (IBinder) svc.getClass().getMethod("asBinder").invoke(svc);
            sb.append("⑥ asBinder: ").append(raw == null ? "null" : ("OK ping=" + raw.pingBinder())).append('\n');
        } catch (Throwable t) {
            sb.append("⑤⑥ 反射 mService: ").append(err(t)).append('\n');
        }
        return sb.toString();
    }

    private static String err(Throwable t) {
        Throwable c = t;
        while (c.getCause() != null) c = c.getCause();
        return c.getClass().getSimpleName() + ": " + c.getMessage();
    }


    static String unsuspendSelf(Context c) {
        try {
            Object dpm = devicePolicyManager(c);
            android.app.admin.DevicePolicyManager d = (android.app.admin.DevicePolicyManager) dpm;
            d.setPackagesSuspended(admin(), new String[]{c.getPackageName()}, false);
            return null;
        } catch (Throwable t) {
            return err(t);
        }
    }




    static android.content.pm.PackageInstaller installer(Context c) throws Exception {
        if (!isGranted()) throw new SecurityException("Dhizuku 未授权");
        Context dz = c.createPackageContext(PKG, 2);
        android.content.pm.PackageInstaller pi = dz.getPackageManager().getPackageInstaller();
        java.lang.reflect.Field fn = android.content.pm.PackageInstaller.class
                .getDeclaredField("mInstallerPackageName");
        fn.setAccessible(true);
        fn.set(pi, PKG);
        java.lang.reflect.Field fi = android.content.pm.PackageInstaller.class
                .getDeclaredField("mInstaller");
        fi.setAccessible(true);
        Object svc = fi.get(pi);
        IBinder raw = (IBinder) svc.getClass().getMethod("asBinder").invoke(svc);
        Class<?> stub = Class.forName("android.content.pm.IPackageInstaller$Stub");
        fi.set(pi, stub.getMethod("asInterface", IBinder.class).invoke(null, wrap(raw)));
        return pi;
    }


    static void wrapSession(android.content.pm.PackageInstaller.Session s) throws Exception {
        java.lang.reflect.Field f = android.content.pm.PackageInstaller.Session.class
                .getDeclaredField("mSession");
        f.setAccessible(true);
        Object svc = f.get(s);
        IBinder raw = (IBinder) svc.getClass().getMethod("asBinder").invoke(svc);
        Class<?> stub = Class.forName("android.content.pm.IPackageInstallerSession$Stub");
        f.set(s, stub.getMethod("asInterface", IBinder.class).invoke(null, wrap(raw)));
    }


    private static final Object RES_LOCK = new Object();
    private static String RES;
    private static boolean RES_DONE;

    private static int RES_CODE = Integer.MIN_VALUE;
    private static String RES_MSG;
    static void deliverResult(String r) {
        deliverResult(r, Integer.MIN_VALUE, null);
    }
    static void deliverResult(String r, int code, String msg) {
        synchronized (RES_LOCK) {
            RES = r;
            RES_CODE = code;
            RES_MSG = msg;
            RES_DONE = true;
            RES_LOCK.notifyAll();
        }
    }
    static int lastCode() { return RES_CODE; }
    static String lastMsg() { return RES_MSG; }
    static void resetResult() {
        synchronized (RES_LOCK) {
            RES = null; RES_MSG = null;
            RES_CODE = Integer.MIN_VALUE;
            RES_DONE = false;
        }
    }
    private static String awaitResult() {
        return awaitResult(60000L);
    }

    private static String awaitResult(long timeoutMs) {
        long deadline = System.currentTimeMillis() + timeoutMs;
        synchronized (RES_LOCK) {
            while (!RES_DONE && System.currentTimeMillis() < deadline) {
                try { RES_LOCK.wait(400L); } catch (InterruptedException ignored) { }
            }
            String r = RES_DONE ? RES : "超时未收到安装结果（可能被系统拦了）";
            RES_DONE = false;
            RES = null;
            return r;
        }
    }


    private static boolean pkgInstalled(Context c, String pkg) {
        if (pkg == null) return false;
        try {
            c.getPackageManager().getPackageInfo(pkg, 0);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }


    private static String awaitInstallDone(Context c, String target, long t0,
                                          boolean existedBefore, long timeoutMs) {
        long deadline = System.currentTimeMillis() + timeoutMs;
        while (System.currentTimeMillis() < deadline) {
            synchronized (RES_LOCK) {
                if (RES_DONE) {
                    String r = RES;
                    RES_DONE = false;
                    RES = null;
                    return r;
                }
            }
            if (target != null) {
                try {
                    android.content.pm.PackageInfo pi = c.getPackageManager()
                            .getPackageInfo(target, 0);
                    long up = pi.lastUpdateTime;

                    if (!existedBefore || up >= t0 - 2000L) {

                        synchronized (RES_LOCK) {
                            if (RES_DONE) {
                                String r = RES;
                                RES_DONE = false;
                                RES = null;
                                return r;
                            }
                        }
                        return "成功 " + target + "（已按包状态确认 lastUpdateTime=" + up + "）";
                    }
                } catch (Throwable ignored) { }
            }
            try {
                Thread.sleep(300L);
            } catch (InterruptedException ignored) { }
        }
        return "超时未收到安装结果（可能被系统拦了）";
    }


    static String installApk(Context c, String path) {

        return installApk(c, path, 0x00000002);
    }


    static String installApk(Context c, String path, int flags) {
        try {
            connect(c);
            if (!isGranted()) return "Dhizuku 未授权";
            java.io.File src = new java.io.File(path);
            if (!src.exists()) return "文件不存在: " + path;
            java.io.File local = new java.io.File(c.getCacheDir(), "zuku_install.apk");
            java.io.FileInputStream in = new java.io.FileInputStream(src);
            java.io.FileOutputStream out = new java.io.FileOutputStream(local);
            byte[] buf = new byte[64 * 1024];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            out.flush(); out.close(); in.close();

            android.content.pm.PackageInstaller pi = installer(c);
            android.content.pm.PackageInstaller.SessionParams sp =
                    new android.content.pm.PackageInstaller.SessionParams(
                            android.content.pm.PackageInstaller.SessionParams.MODE_FULL_INSTALL);


            try {
                java.lang.reflect.Method m = sp.getClass().getMethod("setInstallFlags", int.class);
                m.setAccessible(true);
                m.invoke(sp, flags);
            } catch (Throwable ignored) { }
            int id = pi.createSession(sp);
            android.content.pm.PackageInstaller.Session ses = pi.openSession(id);
            wrapSession(ses);
            java.io.OutputStream os = ses.openWrite("base.apk", 0, local.length());
            java.io.FileInputStream in2 = new java.io.FileInputStream(local);
            while ((n = in2.read(buf)) > 0) os.write(buf, 0, n);
            os.flush(); os.close(); in2.close();

            String target = archivePkg(c, local);
            boolean existedBefore = pkgInstalled(c, target);
            long t0 = System.currentTimeMillis();
            ses.commit(pendingFor(c, "install"));



            String r = awaitInstallDone(c, target, t0, existedBefore, 20000L);
            try { local.delete(); } catch (Throwable ignored) { }
            return r;
        } catch (Throwable t) {
            return "安装异常 → " + err(t);
        }
    }


    static String uninstallPkg(Context c, String pkg) {
        try {


            connect(c);
            if (!isGranted()) return "Dhizuku 未授权";
            android.content.pm.PackageInstaller pi = installer(c);
            resetResult();
            pi.uninstall(pkg, pendingFor(c, "uninstall"));


            long deadline = System.currentTimeMillis() + 20000L;
            while (System.currentTimeMillis() < deadline) {
                synchronized (RES_LOCK) {
                    if (RES_DONE) {
                        String r = RES_MSG;
                        RES_DONE = false;
                        if (r != null && r.startsWith("成功")) return r;
                    }
                }
                if (!pkgInstalled(c, pkg)) {
                    return "成功 已卸载 " + pkg;
                }
                Thread.sleep(250L);
            }
            return pkgInstalled(c, pkg)
                    ? "超时：卸载未完成（包仍在）"
                    : "成功 已卸载 " + pkg + "（无回执，已按包状态确认）";
        } catch (Throwable t) {
            return "卸载异常 → " + err(t);
        }
    }


    private static String archivePkg(Context c, java.io.File f) {
        try {
            android.content.pm.PackageInfo ai = c.getPackageManager()
                    .getPackageArchiveInfo(f.getAbsolutePath(), 0);
            return ai == null ? null : ai.packageName;
        } catch (Throwable t) {
            return null;
        }
    }

    private static android.content.IntentSender pendingFor(Context c, String action) {



        Intent i = new Intent(c, InstallRx.class);
        i.setAction("com.dhizuku.installer.RESULT." + action);
        i.setPackage(c.getPackageName());
        int flags = android.app.PendingIntent.FLAG_UPDATE_CURRENT;
        if (android.os.Build.VERSION.SDK_INT >= 23) flags |= android.app.PendingIntent.FLAG_IMMUTABLE;
        return android.app.PendingIntent.getBroadcast(c, action.hashCode(), i, flags).getIntentSender();
    }





    private static final class ClientBinder extends android.os.Binder {
        ClientBinder() {
            attachInterface(null, "com.rosan.dhizuku.aidl.IDhizukuClient");
        }

        protected boolean onTransact(int code, Parcel data, Parcel reply, int flags)
                throws RemoteException {
            if (code == 1) {
                data.enforceInterface("com.rosan.dhizuku.aidl.IDhizukuClient");
                reply.writeNoException();
                reply.writeInt(1);
                return true;
            }
            if (code == 0x5f4e5446) {
                reply.writeString("com.rosan.dhizuku.aidl.IDhizukuClient");
                return true;
            }
            return super.onTransact(code, data, reply, flags);
        }
    }


    private static final class Proxy implements IBinder {
        private final IBinder orig;

        Proxy(IBinder orig) { this.orig = orig; }

        public boolean transact(int code, Parcel data, Parcel reply, int flags) {
            Parcel p = Parcel.obtain();
            try {
                p.writeInterfaceToken("com.rosan.dhizuku.server");
                p.writeStrongBinder(orig);
                p.writeInt(code);
                p.writeInt(flags);
                p.appendFrom(data, 0, data.dataSize());
                return binderOrThrow().transact(11, p, reply, 0);
            } catch (Throwable t) {
                return false;
            } finally {
                p.recycle();
            }
        }

        public String getInterfaceDescriptor() {
            try { return orig.getInterfaceDescriptor(); }
            catch (RemoteException e) { return null; }
        }
        public boolean pingBinder() { return orig.pingBinder(); }
        public boolean isBinderAlive() { return orig.isBinderAlive(); }
        public android.os.IInterface queryLocalInterface(String d) { return null; }
        public void dump(java.io.FileDescriptor fd, String[] args) throws RemoteException {
            orig.dump(fd, args);
        }
        public void dumpAsync(java.io.FileDescriptor fd, String[] args) throws RemoteException {
            orig.dumpAsync(fd, args);
        }
        public void linkToDeath(IBinder.DeathRecipient r, int f) throws RemoteException {
            orig.linkToDeath(r, f);
        }
        public boolean unlinkToDeath(IBinder.DeathRecipient r, int f) {
            return orig.unlinkToDeath(r, f);
        }
    }
}
