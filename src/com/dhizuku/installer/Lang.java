package com.dhizuku.installer;

import android.content.Context;
import android.content.SharedPreferences;

final class Lang {

    static final String SP = "sideload_lang";
    static final String KEY = "code";

    static final String[] CODES = {"zh", "en", "ja", "ko", "fr", "de", "es", "ru"};
    static final String[] NAMES = {
            "简体中文", "English", "日本語", "한국어",
            "Français", "Deutsch", "Español", "Русский"
    };

    private static final String[][] T = {
            {"authorized", "已授权（可走 DeviceOwner）", "Authorized (DeviceOwner)", "認可済み（DeviceOwner）", "승인됨（DeviceOwner）", "Autorisé (DeviceOwner)", "Autorisiert (DeviceOwner)", "Autorizado (DeviceOwner)", "Авторизовано (DeviceOwner)"},
            {"notAuthorized", "未授权", "Not authorized", "未認可", "미승인", "Non autorisé", "Nicht autorisiert", "No autorizado", "Не авторизовано"},
            {"checkAuth", "检查 Dhizuku 授权", "Check Dhizuku Authorization", "Dhizuku 認可を確認", "Dhizuku 승인 확인", "Vérifier l'autorisation Dhizuku", "Dhizuku-Autorisierung prüfen", "Verificar autorización Dhizuku", "Проверить авторизацию Dhizuku"},
            {"installApk", "静默安装 APK", "Silent Install APK", "APK サイレントインストール", "APK 무음 설치", "Installation silencieuse APK", "APK still installieren", "Instalación silenciosa APK", "Тихая установка APK"},
            {"uninstallApp", "静默卸载应用", "Silent Uninstall App", "アプリをサイレント削除", "앱 무음 제거", "Désinstallation silencieuse", "App still deinstallieren", "Desinstalación silenciosa", "Тихое удаление приложения"},
            {"viewVersion", "查看已装版本", "View Installed Version", "インストール済みバージョン", "설치된 버전 보기", "Voir la version installée", "Installierte Version anzeigen", "Ver versión instalada", "Посмотреть установленную версию"},
            {"settings", "设置", "Settings", "設定", "설정", "Paramètres", "Einstellungen", "Ajustes", "Настройки"},
            {"installMode", "安装方式", "Install Method", "インストール方法", "설치 방식", "Méthode d'installation", "Installationsmethode", "Método de instalación", "Способ установки"},
            {"permissions", "权限", "Permissions", "権限", "권한", "Autorisations", "Berechtigungen", "Permisos", "Разрешения"},
            {"about", "关于", "About", "このアプリについて", "정보", "À propos", "Über", "Acerca de", "О программе"},
            {"language", "语言", "Language", "言語", "언어", "Langue", "Sprache", "Idioma", "Язык"},
            {"followSystem", "跟随系统", "Follow system", "システムに従う", "시스템 설정 따르기", "Suivre le système", "Systemeinstellung", "Seguir el sistema", "Как в системе"},
            {"systemInstall", "系统安装", "System Install", "システムインストール", "시스템 설치", "Installation système", "Systeminstallation", "Instalación del sistema", "Системная установка"},
            {"shizukuInstall", "Shizuku 安装", "Shizuku Install", "Shizuku インストール", "Shizuku 설치", "Installation Shizuku", "Shizuku-Installation", "Instalación Shizuku", "Установка Shizuku"},
            {"dhizukuInstall", "Dhizuku 安装", "Dhizuku Install", "Dhizuku インストール", "Dhizuku 설치", "Installation Dhizuku", "Dhizuku-Installation", "Instalación Dhizuku", "Установка Dhizuku"},
            {"checkSystem", "检查系统安装程序", "Check System Installer", "システムインストーラを確認", "시스템 설치 프로그램 확인", "Vérifier l'installeur système", "Systeminstaller prüfen", "Verificar instalador del sistema", "Проверить системный установщик"},
            {"statusOk", "状态：可用", "Status: Available", "状態：利用可能", "상태: 사용 가능", "État : disponible", "Status: verfügbar", "Estado: disponible", "Статус: доступно"},
            {"statusBad", "状态：异常", "Status: Unavailable", "状態：異常", "상태: 이상", "État : indisponible", "Status: Fehler", "Estado: error", "Статус: ошибка"},
            {"useCurrentMode", "使用当前安装方式", "Use current method", "現在の方法を使用", "현재 방식 사용", "Utiliser la méthode actuelle", "Aktuelle Methode verwenden", "Usar método actual", "Использовать текущий способ"},
            {"currentMode", "当前方式：", "Current: ", "現在の方法：", "현재 방식: ", "Actuel : ", "Aktuell: ", "Actual: ", "Текущий: "},
            {"allFiles", "所有文件访问", "All files access", "すべてのファイルへのアクセス", "모든 파일 접근", "Accès à tous les fichiers", "Zugriff auf alle Dateien", "Acceso a todos los archivos", "Доступ ко всем файлам"},
            {"allFilesDesc", "读取 /sdcard 中的 APK 文件", "Read APK files in /sdcard", "/sdcard の APK を読み取る", "/sdcard 의 APK 읽기", "Lire les APK dans /sdcard", "APK in /sdcard lesen", "Leer APK en /sdcard", "Чтение APK в /sdcard"},
            {"unknownSources", "安装未知应用", "Install unknown apps", "不明なアプリのインストール", "알 수 없는 앱 설치", "Installer des apps inconnues", "Unbekannte Apps installieren", "Instalar apps desconocidas", "Установка неизвестных приложений"},
            {"unknownSourcesDesc", "系统安装程序所需", "Required by system installer", "システムインストーラに必要", "시스템 설치 프로그램 필요", "Requis par l'installeur", "Vom Systeminstaller benötigt", "Requerido por el instalador", "Требуется системному установщику"},
            {"dhizukuAuth", "Dhizuku 授权", "Dhizuku Authorization", "Dhizuku 認可", "Dhizuku 승인", "Autorisation Dhizuku", "Dhizuku-Autorisierung", "Autorización Dhizuku", "Авторизация Dhizuku"},
            {"dhizukuAuthDesc", "静默安装 / 卸载所需", "Required for silent install/uninstall", "サイレント操作に必要", "무음 설치/제거 필요", "Requis pour l'installation silencieuse", "Für stille Installation nötig", "Requerido para instalación silenciosa", "Нужно для тихой установки"},
            {"checkUpdate", "检查更新", "Check for updates", "更新を確認", "업데이트 확인", "Vérifier les mises à jour", "Nach Updates suchen", "Buscar actualizaciones", "Проверить обновления"},
            {"licenses", "开源许可声明", "Open source licenses", "オープンソースライセンス", "오픈소스 라이선스", "Licences open source", "Open-Source-Lizenzen", "Licencias de código abierto", "Лицензии открытого кода"},
            {"close", "关闭", "Close", "閉じる", "닫기", "Fermer", "Schließen", "Cerrar", "Закрыть"},
            {"ok", "确定", "OK", "OK", "확인", "OK", "OK", "Aceptar", "ОК"},
            {"back", "返回", "Back", "戻る", "뒤로", "Retour", "Zurück", "Atrás", "Назад"}
    };

    private Lang() { }

    static String code(Context c) {
        try {
            return c.getSharedPreferences(SP, Context.MODE_PRIVATE).getString(KEY, "");
        } catch (Throwable t) { return ""; }
    }

    static void set(Context c, String code) {
        try {
            c.getSharedPreferences(SP, Context.MODE_PRIVATE).edit().putString(KEY, code).apply();
        } catch (Throwable ignored) { }
    }

    static int index(Context c) {
        String cd = code(c);
        for (int i = 0; i < CODES.length; i++) {
            if (CODES[i].equals(cd)) return i;
        }
        return 0;
    }

    static String s(Context c, String key) {
        int idx = index(c);
        for (String[] row : T) {
            if (row[0].equals(key)) {
                int col = idx + 1;
                if (col < row.length && row[col] != null && row[col].length() > 0) return row[col];
                return row[1];
            }
        }
        return key;
    }
}
